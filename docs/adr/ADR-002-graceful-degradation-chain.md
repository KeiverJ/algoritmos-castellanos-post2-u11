# ADR-002: Cadena de fallback para degradación controlada en ProductCatalogService

## Estado

Aceptado — 2026-05-13

## Contexto

`ProductCatalogService` depende de múltiples fuentes de datos (base de datos primaria, caché Redis, catálogo estático) para servir productos por categoría. En escenarios de producción, cualquiera de estas fuentes puede fallar por timeout, desconexión o sobrecarga. Se necesita una estrategia que garantice **disponibilidad continua** del servicio, incluso con datos menos actualizados, registrando cada degradación para monitoreo.

## Opciones Consideradas

### 1. Circuit Breaker (Resilience4j / Hystrix)

- **Ventaja:** aísla fallos, previene cascadas, y permite monitoreo con métricas (half-open, open, closed). Es el estándar de facto en arquitecturas de microservicios.
- **Desventaja:** introduce una dependencia externa significativa (Resilience4j o Hystrix). Para un servicio con solo tres fuentes estáticas conocidas, la complejidad de configurar umbrales, ventanas de tiempo y estados del circuit breaker es desproporcionada al problema. Además, no aplica directamente a fuentes de datos internas.

### 2. Degradación inmediata con respuesta vacía

- **Ventaja:** la implementación más simple: si la fuente primaria falla, se retorna una lista vacía o un error HTTP 503.
- **Desventaja:** viola el principio de graceful degradation. El usuario recibe una experiencia degradada sin intentar fuentes alternativas, lo que es inaceptable para un catálogo de productos que tiene datos cacheados disponibles.

### 3. Retry con backoff exponencial

- **Ventaja:** puede recuperarse de fallos transitorios (picos de latencia, timeouts puntuales).
- **Desventaja:** no resuelve fallos persistentes (base de datos caída, Redis desconectado). Aumenta la latencia del request al reintentar operaciones fallidas, empeorando la experiencia del usuario. No proporciona datos alternativos.

### 4. Cadena de fallback con logging por nivel (elegida)

- **Ventaja:** el servicio intenta la fuente más fiable primero (DB) y degrada progresivamente (caché → estático). Cada degradación se registra como `WARNING` para alertar al equipo de operaciones. La implementación es directa, sin dependencias externas, y cada nivel es testeable de forma aislada.
- **Desventaja:** la cadena de fallbacks es estática y lineal; si se agregan más fuentes, el método crece en complejidad. No previene la cascada de reintentos si el llamador invoca repetidamente el servicio.

## Decisión

Se elige una **cadena de fallback con logging por nivel** implementada directamente en `ProductCatalogService`. Los tres niveles son:

1. **Base de datos primaria** — fuente más actualizada.
2. **Caché (Redis)** — datos recientes pero potencialmente desactualizados.
3. **Catálogo estático** — datos de emergencia que siempre están disponibles (fail-safe).

Cada transición de nivel registra un `log.warn()` con el motivo del fallo.

## Consecuencias

### Positivas

- El servicio **siempre retorna datos válidos**, garantizando disponibilidad al 100%.
- Los `WARNING` en los logs permiten **monitoreo y alertas** proactivas sin instrumentación adicional.
- Cada nivel de fallback es **testeable de forma aislada** con mocks, lo que mejora la mantenibilidad.
- No se requieren dependencias externas (Resilience4j, Hystrix).

### Negativas

- La cadena es **estática**: agregar un cuarto nivel requiere modificar el método `listProducts()`.
- No hay **protección contra invocaciones repetidas** a fuentes fallidas (no hay circuit breaker).
- Los datos del catálogo estático pueden estar **significativamente desactualizados**, lo que el usuario final no distingue.
- En un futuro con más fuentes de datos, convendría refactorizar hacia un patrón Chain of Responsibility para mayor extensibilidad.

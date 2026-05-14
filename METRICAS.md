# Métricas de Calidad — Post-Contenido 2, Unidad 11

## Resumen de Ejecución

| Métrica                  | Valor                |
|--------------------------|----------------------|
| Tests ejecutados         | 26                   |
| Tests fallidos           | 0                    |
| Cobertura instrucciones  | 100% (300/300)       |
| Cobertura ramas          | 100% (18/18)         |
| Warnings de compilación  | 0                    |
| Verificación JaCoCo      | ✅ Pasó              |

## Desglose por Componente

### Result\<T,E\> (`ResultTest`)

| Test | Descripción | Resultado |
|------|-------------|-----------|
| `okCreaResultadoExitoso` | `ok()` establece `isOk=true`, `isErr=false` | ✅ |
| `errCreaResultadoFallido` | `err()` establece `isErr=true`, `isOk=false` | ✅ |
| `retornaValorCuandoOk` | `getOrThrow()` retorna valor en `Ok` | ✅ |
| `lanzaExcepcionCuandoErr` | `getOrThrow()` lanza `RuntimeException` en `Err` | ✅ |
| `transformaValorCuandoOk` | `map()` transforma el valor exitoso | ✅ |
| `propagaErrorCuandoErr` | `map()` propaga el error sin transformar | ✅ |
| `encadenaOperacionExitosa` | `flatMap()` encadena operaciones exitosas | ✅ |
| `propagaErrorDeFuncionEncadenada` | `flatMap()` propaga error de función interna | ✅ |
| `propagaErrorOriginalCuandoErr` | `flatMap()` propaga error original | ✅ |

### UserService (`UserServiceTest`)

| Test | Descripción | Resultado |
|------|-------------|-----------|
| `retornaOkCuandoUsuarioExiste` | `findById` retorna `Ok(User)` cuando existe | ✅ |
| `retornaErrCuandoIdNull` | `findById(null)` retorna `Err` | ✅ |
| `retornaErrCuandoIdBlanco` | `findById("   ")` retorna `Err` | ✅ |
| `retornaErrCuandoUsuarioNoExiste` | `findById("inexistente")` retorna `Err` | ✅ |
| `retornaOkCuandoRegistroExitoso` | `register` con datos válidos retorna `Ok(User)` | ✅ |
| `retornaErrCuandoEmailInvalido` | `register` con email inválido retorna `Err` | ✅ |
| `retornaErrCuandoEmailYaRegistrado` | `register` con email duplicado retorna `Err` | ✅ |
| `lanzaExcepcionSiRepositoryNull` | Constructor valida dependencia no nula | ✅ |
| `lanzaExcepcionSiValidatorNull` | Constructor valida dependencia no nula | ✅ |

### ProductCatalogService (`ProductCatalogServiceTest`)

| Test | Nivel | Descripción | Resultado |
|------|-------|-------------|-----------|
| `retornaProductosDePrimaria` | 1 | DB disponible → retorna datos de DB | ✅ |
| `usaCacheCuandoPrimariaFalla` | 2 | DB falla → retorna datos de caché | ✅ |
| `usaEstaticoCuandoAmbosNivelesFallan` | 3 | DB y caché fallan → catálogo estático | ✅ |
| `usaEstaticoCuandoCacheVacio` | 3 | DB falla, caché vacío → catálogo estático | ✅ |
| `usaEstaticoCuandoCacheRetornaNull` | 3 | DB falla, caché null → catálogo estático | ✅ |
| `lanzaExcepcionSiDbNull` | — | Constructor valida dependencia no nula | ✅ |
| `lanzaExcepcionSiCacheNull` | — | Constructor valida dependencia no nula | ✅ |
| `lanzaExcepcionSiFallbackNull` | — | Constructor valida dependencia no nula | ✅ |

## Análisis de Diseño

### Decisiones Clave

1. **Result\<T,E\> vs Excepciones:** El tipo `Result` hace explícito en la firma del método que la operación puede fallar, eliminando excepciones invisibles. Ver [ADR-001](docs/adr/ADR-001-result-type-for-error-handling.md).

2. **Cadena de fallback vs Circuit Breaker:** La cadena lineal de fallback es suficiente para tres fuentes conocidas y no requiere dependencias externas. Ver [ADR-002](docs/adr/ADR-002-graceful-degradation-chain.md).

### Características Java 17+ Utilizadas

| Característica | Uso |
|----------------|-----|
| Sealed interfaces | `Result<T,E>` con `permits Ok, Err` |
| Records | `Ok`, `Err`, `User`, `Product` |
| Pattern matching (switch) | `getOrThrow()`, `map()`, `flatMap()` |
| Switch expressions | Retorno directo sin `break` |

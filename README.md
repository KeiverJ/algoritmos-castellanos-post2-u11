# Calidad del Diseño: Mantenibilidad y Robustez

**Diseño de Algoritmos y Sistemas — Unidad 11, Post-Contenido 2**  
**Universidad de Santander (UDES) — Ingeniería de Sistemas 2026**  
**Autor:** Keiver Castellanos

---

## Objetivo

Implementar un mecanismo de manejo de errores robusto usando el tipo `Result<T,E>` con sealed interfaces de Java 17+, aplicar graceful degradation en un servicio con múltiples puntos de falla, y documentar decisiones de diseño en formato ADR (Architecture Decision Record) usando la plantilla MADR.

---

## Tecnologías y Versiones

| Tecnología        | Versión   |
|-------------------|-----------|
| Java (JDK)        | 21        |
| Maven             | 3.9.12    |
| JUnit 5           | 5.10.2    |
| Mockito           | 5.11.0    |
| AssertJ           | 3.25.3    |
| SLF4J             | 2.0.12    |
| Logback           | 1.4.14    |
| JaCoCo            | 0.8.11    |

---

## Estructura del Proyecto

```
algoritmos-castellanos-post2-u11/
├── pom.xml
├── README.md
├── METRICAS.md
├── .gitignore
├── capturas/
│   ├── 01-tests-exitosos.png
│   ├── 02-cobertura-jacoco.png
│   └── 03-jacoco-reporte.png
├── docs/adr/
│   ├── ADR-001-result-type-for-error-handling.md
│   └── ADR-002-graceful-degradation-chain.md
└── src/
    ├── main/java/com/diseno/calidad/
    │   ├── catalog/
    │   │   ├── ProductCache.java
    │   │   ├── ProductDatabase.java
    │   │   └── StaticCatalog.java
    │   ├── exception/
    │   │   ├── CacheException.java
    │   │   ├── DatabaseException.java
    │   │   └── UserException.java
    │   ├── model/
    │   │   ├── Product.java
    │   │   └── User.java
    │   ├── repository/
    │   │   └── UserRepository.java
    │   ├── result/
    │   │   └── Result.java
    │   ├── service/
    │   │   ├── ProductCatalogService.java
    │   │   └── UserService.java
    │   └── validation/
    │       └── EmailValidator.java
    ├── main/resources/
    │   └── logback.xml
    └── test/java/com/diseno/calidad/
        ├── result/
        │   └── ResultTest.java
        └── service/
            ├── ProductCatalogServiceTest.java
            └── UserServiceTest.java
```

---

## Prerrequisitos

1. **Java 21** instalado y configurado en `JAVA_HOME`.
2. **Maven 3.8+** disponible en el `PATH`.

---

## Compilación y Ejecución

```bash
# Compilar y ejecutar todas las pruebas
mvn clean test

# Ejecutar pruebas + verificar cobertura mínima (≥80% instrucciones, ≥70% ramas)
mvn clean verify

# Generar reporte HTML de cobertura JaCoCo
mvn clean test jacoco:report
# El reporte se genera en: target/site/jacoco/index.html
```

---

## Funcionalidades Principales

### 1. Tipo `Result<T,E>` — Manejo de errores sin excepciones

Sealed interface con dos variantes (`Ok` y `Err`) implementadas como records. Proporciona:

- `ok(T)` / `err(E)` — fábricas estáticas
- `isOk()` / `isErr()` — inspección de estado
- `getOrThrow()` — extracción con pattern matching
- `map(Function)` — transformación del valor exitoso
- `flatMap(Function)` — composición monádica de operaciones

### 2. `UserService` — Operaciones de usuario con Result

- `findById(String)` → `Result<User, UserException>` — busca usuario por ID
- `register(String, String)` → `Result<User, UserException>` — registra usuario validando email

Ningún método lanza excepciones para flujo de control; los errores son valores explícitos en el tipo de retorno.

### 3. `ProductCatalogService` — Degradación controlada

Implementa tres niveles de fallback con logging:

| Nivel | Fuente              | Condición de activación          |
|-------|---------------------|----------------------------------|
| 1     | Base de datos       | Fuente primaria, siempre se intenta primero |
| 2     | Caché (Redis)       | Se activa si la DB lanza `DatabaseException` |
| 3     | Catálogo estático   | Se activa si la caché falla o está vacía |

Cada degradación emite un `log.warn()` para trazabilidad operativa.

---

## Decisiones de Arquitectura (ADRs)

| ADR | Título | Estado |
|-----|--------|--------|
| [ADR-001](docs/adr/ADR-001-result-type-for-error-handling.md) | Uso de Result\<T,E\> para manejo de errores | Aceptado |
| [ADR-002](docs/adr/ADR-002-graceful-degradation-chain.md) | Cadena de fallback para degradación controlada | Aceptado |

---

## Pruebas Ejecutadas

| Clase de Test                   | Tests | Cobertura |
|---------------------------------|-------|-----------|
| `ResultTest`                    | 9     | isOk, isErr, getOrThrow, map, flatMap |
| `UserServiceTest`               | 9     | findById (éxito, null, blanco, no encontrado), register (éxito, email inválido, duplicado), constructor |
| `ProductCatalogServiceTest`     | 8     | Nivel 1 (DB ok), Nivel 2 (caché), Nivel 3 (estático por fallo, vacío, null), constructor |
| **Total**                       | **26** | **100% instrucciones, 100% ramas** |

Validación:
```
mvn clean verify
# [INFO] Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
# [INFO] All coverage checks have been met.
# [INFO] BUILD SUCCESS
```

### Cobertura JaCoCo por paquete

| Paquete | Instrucciones | Ramas |
|---------|---------------|-------|
| `com.diseno.calidad.service` | 100% (154/154) | 100% (12/12) |
| `com.diseno.calidad.result` | 100% (110/110) | 100% (6/6) |
| `com.diseno.calidad.model` | 100% (24/24) | n/a |
| `com.diseno.calidad.exception` | 100% (12/12) | n/a |
| **Total** | **100% (300/300)** | **100% (18/18)** |

---

## Evidencia de Ejecución

### Tests exitosos (`mvn clean test`)

![Tests exitosos](capturas/01-tests-exitosos.png)

### Verificación de cobertura (`mvn clean verify`)

![Cobertura verificada](capturas/02-cobertura-jacoco.png)

### Reporte JaCoCo en navegador

![Reporte JaCoCo](capturas/03-jacoco-reporte.png)

---

## Cobertura de Rúbrica

| Criterio | Evidencia | Peso |
|----------|-----------|------|
| **Implementación** | `Result<T,E>` con sealed interface + pattern matching; `ProductCatalogService` con 3 niveles de fallback; compila sin warnings | 40% |
| **Funcionalidad** | 26 tests pasan; cobertura 100% instrucciones y ramas; los 3 caminos de degradación probados | 25% |
| **Documentación** | ADR-001 y ADR-002 con todos los campos MADR; README enlaza a ADRs | 20% |
| **Estilo y convenciones** | Sealed interface, records, switch expressions, Javadoc en métodos públicos | 15% |

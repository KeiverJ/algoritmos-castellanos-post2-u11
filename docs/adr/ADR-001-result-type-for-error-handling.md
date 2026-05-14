# ADR-001: Uso de Result\<T,E\> para manejo de errores en la capa de servicio

## Estado

Aceptado — 2026-05-13

## Contexto

`UserService` necesita comunicar errores de validación y búsqueda al llamador. Las excepciones checked acoplan las firmas, las unchecked son invisibles en los contratos, y `Optional<T>` no transporta la causa del error. Se requiere un mecanismo que haga explícito el resultado fallido **sin usar excepciones para flujo de control**, manteniendo la composabilidad funcional.

## Opciones Consideradas

### 1. Excepciones checked

- **Ventaja:** el compilador fuerza el manejo en el llamador.
- **Desventaja:** acoplan las firmas de los métodos y generan bloques `try/catch` anidados que dificultan la composición de operaciones. Rompen las lambdas de la API funcional de Java.

### 2. Excepciones unchecked

- **Ventaja:** son fáciles de lanzar y no contaminan las firmas.
- **Desventaja:** son invisibles en el contrato del método; el llamador puede olvidar manejarlas, provocando fallos silenciosos o propagaciones inesperadas en producción.

### 3. Optional\<T\>

- **Ventaja:** indica explícitamente la ausencia de un valor.
- **Desventaja:** no transporta la causa del error. Para un servicio que necesita diferenciar entre "usuario no encontrado", "email inválido" y "email duplicado", `Optional.empty()` es insuficiente.

### 4. Result\<T,E\> con sealed interface (elegida)

- **Ventaja:** el error es visible en la firma del método (`Result<User, UserException>`), se puede encadenar operaciones con `map`/`flatMap` sin `try/catch` intermedios, y el compilador verifica la exhaustividad del `switch` gracias a las sealed interfaces.
- **Desventaja:** requiere que los llamadores manejen explícitamente el caso `Err`, lo que puede ser más verboso en código procedural lineal.

## Decisión

Se elige **Result\<T,E\>** implementado con sealed interface de Java 17+. Las variantes `Ok` y `Err` se definen como records internos, y se usa pattern matching con switch expressions para la extracción de valores.

## Consecuencias

### Positivas

- Los errores son **visibles en la firma** del método, eliminando sorpresas para el llamador.
- Se puede **encadenar operaciones** (`map`, `flatMap`) sin bloques `try/catch` intermedios.
- El compilador garantiza **exhaustividad** en los `switch` sobre el tipo sellado.
- Compatible con el estilo funcional de Java 17+ (records, switch expressions).

### Negativas

- Requiere que los llamadores manejen explícitamente el caso `Err`, lo que **aumenta la verbosidad** en código procedural simple.
- Introduce un tipo adicional que los nuevos integrantes del equipo deben aprender.
- No es un estándar de la biblioteca estándar de Java (a diferencia de Rust o Kotlin), lo que puede causar fricción en equipos con baja familiaridad funcional.

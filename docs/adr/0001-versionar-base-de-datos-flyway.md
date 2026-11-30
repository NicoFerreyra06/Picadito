# 0001. Versionado de la estructura de la base de datos con flyway

- Estado: aceptado
- Fecha: 2026-11-12

## Contexto

Nuestro esquema crece paso a paso, lo construimos sprint a sprint y queremos dejar un registro de los cambios en la base de datos, además de que si usáramos ddl-auto = update al renombrar un campo dejamos datos huérfanos, en producción esto es peligroso ya que deberíamos editarlo a mano en sql.

## Opciones consideradas

- `ddl-auto=update`: Hibernate modifica las tablas al arrancar la app según las entidades. Solo agrega, no renombra ni borra, y no deja registro de qué cambió.
- Liquibase: cada cambio del esquema es un archivo versionado que se aplica en orden. Se escribe principalmente en XML, YAML o JSON, con SQL como opción.
- Flyway: cada cambio del esquema es un archivo SQL numerado (`V1__`, `V2__`) que se aplica en orden y queda registrado en la base.

## Decisión

Elegimos **Flyway** porque preferimos escribir archivos en SQL ya que es más directo escribirlo que es el idioma de Postgres, en vez de que liquibase lo tenga que traducir desde yaml.

## Consecuencias

### Positivas:

- Cualquiera que clone el repo arma la misma base aplicando las migraciones en orden. Lo mismo pasa en los tests y en producción.
- Se puede renombrar o modificar columnas sin dejar datos huérfanos, porque el cambio lo escribo yo en SQL.
- Cada cambio queda versionado y pasa por un PR.

### Negativas

- Una migración aplicada no se edita: para corregirla hay que escribir una nueva (V2).
- Ahora el proceso de escribir tablas es manual.

# Catalog Performance Lab

Ejemplo de catalogo con arquitectura hexagonal. El modulo Maven esta en
`catalog-performance-lab/` y necesita Java 25 y PostgreSQL.

## Puertos, casos de uso y adaptadores

| Pieza | Implementacion | Responsabilidad |
| --- | --- | --- |
| Dominio | `domain/model` | Modelos `Product` y `Category`, sin dependencias de Spring o JPA. |
| Puerto de entrada | `application/port/in/FindProductByIdUseCase` | Define una operacion que la aplicacion ofrece. |
| Caso de uso | `application/usecase/FindProductByIdService` | Implementa esa operacion usando el puerto de salida. |
| Puertos de salida | `domain/persistence/ProductRepository` y `CategoryRepository` | Contratos de persistencia que trabajan con modelos del dominio. |
| Adaptadores de salida | `infraestructure/persistence/*RepositoryAdapter` | Implementan los contratos del dominio, delegan en Spring Data y convierten entidades JPA a modelos. |
| Repositorios Spring Data | `infraestructure/persistence/Jpa*Repository` | Extienden `JpaRepository` y trabajan exclusivamente con entidades JPA. |
| Adaptador de entrada | `infraestructure/rest/CatalogController` | Traduce HTTP al puerto de entrada y convierte el resultado en una respuesta HTTP. |
| Configuracion | `infraestructure/config/UseCaseConfiguration` | Conecta las implementaciones con Spring sin introducir Spring en dominio o aplicacion. |

Los repositorios del dominio **ya son puertos de salida**: no hace falta duplicarlos
en otra carpeta `port/out`. La ubicacion puede variar; lo importante es que el
nucleo no conozca JPA ni infraestructura. Una clase adaptadora **implementa** la
interfaz del dominio (`implements`); la interfaz Spring Data **extiende**
`JpaRepository` (`extends`), cuya implementacion genera Spring.

El flujo de `findProductById` es:

```text
GET /catalog/{id}
  -> CatalogController
  -> FindProductByIdUseCase          (puerto de entrada)
  -> FindProductByIdService          (caso de uso)
  -> ProductRepository               (puerto de salida)
  -> ProductRepositoryAdapter        (adaptador de salida)
  -> JpaProductRepository -> PostgreSQL
```

El servicio solo conoce `ProductRepository`: puede probarse sin base de datos.
El adaptador convierte `ProductEntity` en `Product` dentro de una transaccion
de lectura, sin exponer relaciones JPA al controlador. Si no existe el producto,
el caso de uso devuelve `Optional.empty()` y **el controlador**, no el dominio,
decide responder `404`.

Operaciones de persistencia implementadas:

- Productos: `findById` y `findByCategory_Id` (por identificador de categoria,
  numero de pagina y tamano).
- Categorias: `findBySlug` y `save` (crea una categoria sin trasladar el ID de
  entrada y devuelve el modelo con el ID generado por la base de datos; no actualiza).

La busqueda por categoria usa `GET /catalog?category=books&page=0&size=20`:
por defecto devuelve 20 productos, con un maximo de 100 y ordenados por ID.
Si la categoria no existe devuelve `404`; si no tiene productos devuelve `[]`.
Los puertos reciben numeros de pagina y tamano sin depender de Spring Data; el
adaptador JPA construye el `PageRequest` justo antes de consultar la base.

## Ejecucion

En el devcontainer, PostgreSQL es accesible como `postgresql:5432` y el modulo
esta montado en `/app`:

```sh
cd /app
./mvnw spring-boot:run
```

Desde el equipo local, con Java 25 y el PostgreSQL de Docker ya iniciado:

```sh
cd catalog-performance-lab
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/catalog-performance ./mvnw spring-boot:run
```

Flyway aplica `V1__create_catalog_tables.sql` para crear las tablas en una base
vacia; Hibernate valida que el esquema coincide con las entidades.
La migracion no inserta productos. Con un ID existente:

```sh
curl -i http://localhost:8080/catalog/1
```

Respuesta `200` de ejemplo:

```json
{"id":1,"name":"DDD","category_id":3}
```

Si el ID no existe, la respuesta es `404` sin cuerpo.

## Datos para pruebas de carga

Tras arrancar la aplicacion al menos una vez para que Flyway cree las tablas,
ejecuta desde la raiz del repositorio:

```sh
docker compose -f .devcontainer/compose.yaml exec -T postgresql \
  psql -U demo -d catalog-performance -v ON_ERROR_STOP=1 \
  < catalog-performance-lab/scripts/sql/seed-catalog.sql
```

El script, exclusivo de PostgreSQL, crea 100 categorias con slugs
`k6-category-001` a `k6-category-100` y 100.000 productos, 1.000 por categoria.
La base de datos genera los IDs: no presupongas que van del 1 al 100.000.
Al terminar muestra los recuentos por categoria y 10 productos con sus IDs reales
para probar `GET /catalog/{id}`.

Se puede repetir sin duplicar los datos generados: reconoce las categorias por
slug y los productos por nombre y categoria. No borra ni actualiza datos existentes;
los 100.000 productos se suman a los que ya hubiera. Usa los prefijos `k6-category-`
y `k6-product-` exclusivamente para estos datos.
La carga bloquea temporalmente las escrituras de ambas tablas; ejecutala antes,
no durante, las mediciones de k6. Al terminar actualiza las estadisticas del
planificador con `ANALYZE`, sin agregar indices de optimizacion.

## Linea base con k6

`scripts/k6/baseline.js` genera una tasa de llegada constante durante 300
segundos (5 minutos): 700 peticiones/s a productos por ID y 300 peticiones/s
a la primera pagina de 20 productos por categoria. Elige aleatoriamente entre
los IDs exportados y las 100 categorias del conjunto de datos. Estos patrones,
el equipo, las versiones y la fecha forman parte del escenario: conservalos al
comparar resultados.

Con el conjunto de datos cargado y la aplicacion arrancada, exporta los IDs
reales desde PostgreSQL, desde la raiz del repositorio:

```sh
docker compose -f .devcontainer/compose.yaml exec -T postgresql \
  psql -U demo -d catalog-performance -v ON_ERROR_STOP=1 -At \
  -c "SELECT p.id FROM products p JOIN categories c ON c.id = p.category_id WHERE c.slug ~ '^k6-category-[0-9]{3}$' AND p.name ~ '^k6-product-[0-9]{6}$' ORDER BY p.id" \
  > catalog-performance-lab/scripts/k6/product-ids.txt
```

Comprueba que el fichero contiene 100.000 IDs antes de empezar. El archivo queda
local y no se versiona; regeneralos si cambia la base de datos. Si la exportacion
falla, no uses el archivo resultante.

```sh
wc -l catalog-performance-lab/scripts/k6/product-ids.txt
k6 run --summary-export catalog-performance-lab/scripts/k6/baseline-summary.json \
  catalog-performance-lab/scripts/k6/baseline.js
```

La prueba tiene objetivos iniciales de p95 inferior a 50 ms, p99 inferior a
100 ms, errores HTTP y comprobaciones fallidas inferiores al 1 %, y ninguna
iteracion descartada. Las comprobaciones verifican el ID devuelto o que haya
20 productos en la pagina. k6 muestra p50 como `med` y guarda el resumen JSON.
El resumen no guarda la evolucion temporal de CPU ni del pool: recogela en
paralelo con Actuator u otra herramienta, junto con recursos de PostgreSQL y del
generador de carga. Los limites de VUs pueden provocar iteraciones descartadas
si el generador no alcanza la tasa; si ocurre, la prueba no cumple el objetivo.

Antes de ejecutar los 5 minutos, haz una prueba breve de funcionamiento:

```sh
k6 run -e DURATION=10s -e PRODUCT_RATE=7 -e CATEGORY_RATE=3 \
  catalog-performance-lab/scripts/k6/baseline.js
```

Esta prueba corta no es comparable con la linea base. Ejecuta las pruebas solo
contra sistemas propios o autorizados; para otro destino configura `BASE_URL`.

## Prueba de estres con k6

`scripts/k6/stress.js` mantiene la mezcla 70/30 y sube la tasa total en
escalones de 1.000 req/s por minuto (1.000 a 5.000): 10 s de subida y 50 s
estables por escalon. Despues baja a 1.000 req/s durante 90 s para comprobar la
recuperacion (unos 6,5 minutos en total). Requiere el mismo `product-ids.txt`.

```sh
k6 run --summary-export catalog-performance-lab/scripts/k6/stress-summary.json \
  catalog-performance-lab/scripts/k6/stress.js
```

El objetivo es encontrar el punto de ruptura, no aprobar. El resumen muestra
p95, p99 y errores por escalon (`step:1000` ... `step:5000`, `step:recovery`), y
la prueba se aborta si los errores superan el 10 %. Configurable con `STEP_RATE`,
`STEPS`, `PRODUCT_MAX_VUS` y `CATEGORY_MAX_VUS`. k6 se ejecuta en la misma
maquina: si hay iteraciones descartadas con Tomcat y Hikari tranquilos, el
limite es del generador de carga, no de la API.

## Prueba de pico con k6

`scripts/k6/spike.js` mantiene la mezcla 70/30 durante 3 minutos: 60 s a
1.000 req/s, subida a 5.000 req/s en 1 s, 29 s de pico, bajada a 1.000 req/s
en 1 s y 89 s de recuperacion. Requiere el mismo `product-ids.txt`.

```sh
k6 run --summary-export catalog-performance-lab/scripts/k6/spike-summary.json \
  catalog-performance-lab/scripts/k6/spike.js
```

El resumen separa latencias, errores y comprobaciones por fase (`phase:baseline`,
`phase:spike`, `phase:recovery`); las transiciones se incluyen en `spike`.
Los objetivos son p95 < 50 ms, p99 < 100 ms, errores y comprobaciones fallidas
< 1 %, y ninguna iteracion descartada. Incumplirlos marca el resultado como
fallido sin interrumpir la prueba, salvo si la tasa HTTP de errores acumulada
alcanza el 10 %: ese umbral puede abortarla a partir de los 30 s, no exige
30 s consecutivos de errores.

Se preasignan 500 VUs (350/150), ampliables hasta 1.000 (700/300), para reducir
la creacion de VUs durante el pico. Observa tambien los recursos de k6 y los
descartes: las latencias solo describen las peticiones que llegaron a lanzarse.
El trafico programado dura 180 s; las peticiones en curso pueden terminar
durante el periodo de gracia posterior.

## Pruebas

Desde el modulo Maven (o desde `/app` en el devcontainer):

```sh
./mvnw test
```

Las pruebas usan H2 en modo PostgreSQL para comprobar la paginacion, ejecutan
la migracion de Flyway y no necesitan ni modifican PostgreSQL. H2 no sustituye
una comprobacion de compatibilidad con PostgreSQL en un entorno de integracion.
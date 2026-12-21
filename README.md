# Franchise API

API REST **reactiva** para administrar franquicias, sus sucursales y los productos que ofrece cada sucursal.
Construida con **Spring Boot 4 + WebFlux**, **MongoDB**, validaciones **Jakarta**, DTOs y manejo global de
errores con `@RestControllerAdvice`. Empaquetada con **Docker** y desplegada en **Google Cloud Run** con
**MongoDB Atlas**, toda la infraestructura aprovisionada con **Terraform**.

## Demo en la nube

| Recurso | URL |
|---|---|
| API | https://franchise-api-454no2zn4a-uc.a.run.app |
| Swagger | https://franchise-api-454no2zn4a-uc.a.run.app/swagger-ui.html |
| Salud | https://franchise-api-454no2zn4a-uc.a.run.app/actuator/health |

> Cloud Run escala a cero: la primera petición tras un rato sin uso puede tardar unos segundos.

## Criterios cubiertos

| # | Requisito | Estado |
|---|---|---|
| 1 | Proyecto en Spring Boot | ✅ Spring Boot 4.2 · Java 17 |
| 2 | Agregar una franquicia | ✅ `POST /api/v1/franchises` |
| 3 | Agregar una sucursal a una franquicia | ✅ `POST /api/v1/franchises/{franchiseId}/branches` |
| 4 | Agregar un producto a una sucursal | ✅ `POST .../branches/{branchId}/products` |
| 5 | Eliminar un producto de una sucursal | ✅ `DELETE .../products/{productId}` |
| 6 | Modificar el stock de un producto | ✅ `PATCH .../products/{productId}/stock` |
| 7 | Producto con más stock por sucursal de una franquicia | ✅ `GET /api/v1/franchises/{franchiseId}/top-stock-products` |
| 8 | Persistencia en la nube | ✅ MongoDB Atlas |
| + | Empaquetado con Docker | ✅ `Dockerfile` multi-stage + `docker-compose.yml` |
| + | Programación funcional y reactiva | ✅ WebFlux, `Mono`/`Flux`, MongoDB reactivo |
| + | Actualizar nombre de franquicia, sucursal y producto | ✅ `PATCH .../name` |
| + | Persistencia con infraestructura como código | ✅ Terraform (`infra/terraform`) |
| + | Solución desplegada en la nube | ✅ Google Cloud Run + MongoDB Atlas |

## Arquitectura

![Arquitectura](docs/arquitectura.png)

*Fuente editable: [`docs/arquitectura.excalidraw`](docs/arquitectura.excalidraw) (ábrelo en excalidraw.com).*

Capas de la API:

```
Controller (WebFlux + validación Jakarta)
   └─ Service (lógica de negocio, Mono/Flux)
        └─ FranchiseUpdater (leer → modificar → guardar, @Version + reintentos)
             └─ FranchiseRepository (ReactiveMongoRepository)
                  └─ MongoDB · colección franchises
GlobalExceptionHandler (@RestControllerAdvice) → respuestas de error uniformes
```

## Tecnologías

- Java 17 · Spring Boot 4.2 · Spring WebFlux · Project Reactor
- Spring Data MongoDB Reactive · Jakarta Bean Validation · Lombok
- springdoc-openapi (Swagger UI) · Spring Boot Actuator
- JUnit 5 · Mockito · StepVerifier · WebTestClient · JaCoCo
- Docker · Docker Compose · Terraform · Google Cloud Run · Secret Manager · Artifact Registry · MongoDB Atlas

## Modelo de datos

Una sola colección, `franchises`. Las sucursales y los productos van **embebidos** en el documento de la
franquicia; cada uno tiene su propio `id` (UUID).

```json
{
  "id": "6b26e4a20c9c2291af5c4367",
  "name": "Burger Planet",
  "branches": [
    {
      "id": "4585afa6-1c17-424d-a669-54c05659ae68",
      "name": "Sucursal Centro",
      "products": [
        { "id": "a1b2…", "name": "Hamburguesa doble", "stock": 25 },
        { "id": "c3d4…", "name": "Papas grandes", "stock": 60 }
      ]
    }
  ],
  "createdAt": "2026-12-19T20:10:10.987Z",
  "updatedAt": "2026-12-19T20:13:01.614Z"
}
```

**Por qué embebido:** el enunciado es una jerarquía (franquicia → sucursal → producto) y las consultas
siempre parten de una franquicia. Cada cambio es una sola escritura del documento, y el bloqueo optimista
(`@Version`) evita que dos peticiones simultáneas se pisen: ante un conflicto se vuelve a leer y se
reintenta hasta 3 veces.

## Endpoints

Base: `/api/v1/franchises`

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| POST | `/` | Crear franquicia | 201 + `Location` |
| GET | `/` | Listar franquicias | 200 |
| GET | `/{franchiseId}` | Consultar franquicia con sucursales y productos | 200 |
| PATCH | `/{franchiseId}/name` | Cambiar nombre de la franquicia | 200 |
| POST | `/{franchiseId}/branches` | Agregar sucursal | 201 |
| PATCH | `/{franchiseId}/branches/{branchId}/name` | Cambiar nombre de la sucursal | 200 |
| POST | `/{franchiseId}/branches/{branchId}/products` | Agregar producto | 201 |
| DELETE | `/{franchiseId}/branches/{branchId}/products/{productId}` | Eliminar producto | 204 |
| PATCH | `/{franchiseId}/branches/{branchId}/products/{productId}/stock` | Modificar stock | 200 |
| PATCH | `/{franchiseId}/branches/{branchId}/products/{productId}/name` | Cambiar nombre del producto | 200 |
| GET | `/{franchiseId}/top-stock-products` | Producto con más stock de cada sucursal | 200 |

### Ejemplos

```bash
BASE=http://localhost:3080/api/v1/franchises     # o la URL de Cloud Run

# Crear franquicia
curl -X POST $BASE -H "Content-Type: application/json" -d '{"name":"Burger Planet"}'

# Agregar sucursal
curl -X POST $BASE/{franchiseId}/branches -H "Content-Type: application/json" -d '{"name":"Sucursal Centro"}'

# Agregar producto
curl -X POST $BASE/{franchiseId}/branches/{branchId}/products \
  -H "Content-Type: application/json" -d '{"name":"Hamburguesa doble","stock":25}'

# Modificar stock
curl -X PATCH $BASE/{franchiseId}/branches/{branchId}/products/{productId}/stock \
  -H "Content-Type: application/json" -d '{"stock":80}'

# Producto con más stock por sucursal
curl $BASE/{franchiseId}/top-stock-products
```

Respuesta del criterio 7 (un elemento por sucursal; las sucursales sin productos no aparecen; si hay
empate gana el primero en orden alfabético):

```json
[
  { "branchId": "b-1", "branchName": "Sucursal Centro", "productId": "p-2", "productName": "Papas grandes", "stock": 60 },
  { "branchId": "b-2", "branchName": "Sucursal Norte", "productId": "p-3", "productName": "Malteada", "stock": 40 }
]
```

### Validaciones y errores

| Caso | Estado |
|---|---|
| Nombre vacío o de más de 100 caracteres, stock nulo o negativo | 400 |
| JSON mal formado | 400 |
| Franquicia, sucursal o producto inexistente | 404 |
| Nombre repetido (franquicia global; sucursal dentro de su franquicia; producto dentro de su sucursal) | 409 |
| Modificación simultánea después de agotar los reintentos | 409 |
| Error inesperado (el detalle va al log, no al cliente) | 500 |

Formato común de error:

```json
{
  "timestamp": "2026-12-19T20:15:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "La petición tiene datos inválidos",
  "path": "/api/v1/franchises",
  "details": [ { "field": "name", "message": "El nombre de la franquicia es obligatorio" } ]
}
```

## Estructura del proyecto

```
franchise/
├── src/main/java/com/franchise/
│   ├── FranchiseApplication.java
│   └── api/
│       ├── config/          MongoConfig (auditoría), OpenApiConfig
│       ├── controller/      FranchiseController, BranchController, ProductController
│       ├── dto/request/     DTOs de entrada con validaciones Jakarta (records)
│       ├── dto/response/    DTOs de salida y ErrorResponse
│       ├── exception/       GlobalExceptionHandler, ResourceNotFound, DuplicateResource
│       ├── mapper/          FranchiseMapper (modelo ↔ DTO)
│       ├── model/           Franchise (@Document), Branch, Product
│       ├── repository/      FranchiseRepository (ReactiveMongoRepository)
│       └── service/         interfaces, impl/ y support/ (FranchiseUpdater, FranchiseRules)
├── src/main/resources/      application.yml, application-local.yml, application-prod.yml
├── src/test/java/...        pruebas unitarias y de controladores
├── infra/terraform/         Atlas + Google Cloud (Cloud Run, Secret Manager, Artifact Registry)
├── scripts/deploy-gcp.sh    despliegue completo en la nube
├── postman/                 colección y entorno de Postman
├── docs/                    diagrama de arquitectura
├── Dockerfile               build multi-stage (JDK 17 → JRE 17, usuario sin root)
└── docker-compose.yml       API + MongoDB para ejecución local
```

## Ejecución local

### Opción A — Todo en Docker (API + MongoDB) · recomendada

**Requisito:** Docker con Docker Compose. No hace falta instalar Java ni MongoDB.

```bash
git clone https://github.com/jaxy88/franchise.git
cd franchise
cp .env.example .env          # MONGO_ROOT_USER y MONGO_ROOT_PASSWORD (solo letras y números)
docker compose up -d --build
```

| Recurso | URL |
|---|---|
| API | http://localhost:3080 |
| Swagger | http://localhost:3080/swagger-ui.html |
| Salud | http://localhost:3080/actuator/health |
| MongoDB del contenedor | `localhost:27018` (usuario y clave del `.env`, `authSource=admin`) |

- Logs: `docker compose logs -f api`
- Detener: `docker compose down` (agrega `-v` para borrar los datos)
- Si cambias el usuario o la clave del `.env` después del primer arranque, ejecuta
  `docker compose down -v`: MongoDB solo crea el usuario cuando el volumen está vacío.
- Se usa `mongo:7.0` porque MongoDB 8 no arranca en kernels Linux 6.19–7.0.13
  ([SERVER-121912](https://jira.mongodb.org/browse/SERVER-121912)). MongoDB Atlas no se ve afectado.

### Opción B — Desde el IDE o la terminal contra un MongoDB propio

**Requisitos:** Java 17 y un MongoDB accesible.

```bash
export MONGODB_URI="mongodb://USUARIO:CLAVE@localhost:27017/franchises?authSource=admin"
./gradlew bootRun
```

- En IntelliJ: *Run → Edit Configurations → Environment variables* → `MONGODB_URI=...`
- Caracteres especiales de la clave codificados en la URI: `$` → `%24`, `@` → `%40`, `:` → `%3A`.
- Puerto por defecto `8080` (se cambia con `SERVER_PORT`).

## Pruebas

```bash
./gradlew test                # reporte de cobertura: build/reports/jacoco/test/html/index.html
```

- **Servicios y reglas:** JUnit 5 + Mockito + StepVerifier (creación, duplicados, 404, eliminación,
  stock, renombres, producto con más stock, reintentos por conflicto de versión).
- **Controladores:** `@WebFluxTest` + `WebTestClient` (códigos HTTP, validaciones Jakarta y formato de error).
- No necesitan MongoDB.

## Postman

Importa `postman/Franchise-API.postman_collection.json` y
`postman/Franchise-API-Local.postman_environment.json`. Ajusta `baseUrl`
(`http://localhost:3080` en local o la URL de Cloud Run) y ejecuta las carpetas en orden:
las peticiones de creación guardan los ids automáticamente. La carpeta *Errores esperados*
prueba los casos 400, 404 y 409.

## Despliegue en la nube (Terraform + MongoDB Atlas + Google Cloud Run)

| Recurso | Dónde | Archivo |
|---|---|---|
| Proyecto, cluster gratuito, usuario de BD y lista de IPs | MongoDB Atlas | `infra/terraform/atlas.tf` |
| APIs del proyecto, registro de imágenes Docker | Google Cloud (Artifact Registry) | `infra/terraform/gcp.tf` |
| Cadena de conexión (`MONGODB_URI`) | Secret Manager | `infra/terraform/gcp.tf` |
| Cuenta de servicio con acceso solo a su secreto | IAM | `infra/terraform/gcp.tf` |
| API (contenedor, escala 0–2 instancias) | Cloud Run | `infra/terraform/gcp.tf` |
| Proveedores y variables | — | `versions.tf`, `variables.tf`, `outputs.tf` |

### Requisitos

- Terraform ≥ 1.6, Docker y Google Cloud CLI (`gcloud`)
- Proyecto de Google Cloud con facturación activa
- Organización de MongoDB Atlas con una **cuenta de servicio**
  (*Access Manager → Applications → Service Accounts*), rol **Organization Project Creator**
  y tu IP en su lista de acceso

### Pasos

```bash
# 1. Sesión de Google Cloud (credenciales que usa Terraform)
gcloud auth login
gcloud auth application-default login
gcloud config set project TU_PROYECTO_GCP

# 2. Variables del despliegue
cp infra/terraform/terraform.tfvars.example infra/terraform/terraform.tfvars
#    → completa atlas_org_id y gcp_project_id

# 3. Credenciales de Atlas (elige una forma; ninguna se sube a git)
#    a) Archivo infra/terraform/secrets.auto.tfvars:
#         atlas_client_id     = "mdb_sa_id_..."
#         atlas_client_secret = "mdb_sa_sk_..."
#    b) Variables de entorno:
export TF_VAR_atlas_client_id="mdb_sa_id_..."
export TF_VAR_atlas_client_secret="mdb_sa_sk_..."

# 4. Desplegar
./scripts/deploy-gcp.sh
```

El script hace, en orden:

1. `terraform apply` de la base: Atlas, registro de imágenes, secreto y permisos (sin Cloud Run todavía).
2. `docker build` de la imagen (tag = hash corto del commit).
3. `docker push` a Artifact Registry.
4. `terraform apply` completo: despliega Cloud Run con esa imagen e imprime la URL pública.

Comandos útiles:

- Ver la URL: `terraform -chdir=infra/terraform output service_url`
- Publicar una nueva versión: haz commit y vuelve a correr `./scripts/deploy-gcp.sh`
- Logs del servicio: `gcloud run services logs read franchise-api --region us-central1 --limit 50`
- Ver los datos: Atlas → proyecto `franchise-api` → *Data Explorer* → `franchises.franchises`
- Eliminar todo: `terraform -chdir=infra/terraform destroy`

### Archivos locales que genera Terraform (no se suben)

| Archivo | Contenido |
|---|---|
| `infra/terraform/.terraform/` | Proveedores descargados por `terraform init` |
| `terraform.tfstate`, `terraform.tfstate.backup` | Estado; incluye la contraseña de la BD y la URI de Atlas |
| `terraform.tfvars`, `secrets.auto.tfvars` | Org id, proyecto y credenciales de Atlas |

`.terraform.lock.hcl` **sí** se versiona: fija las versiones de los proveedores.

## Decisiones y limitaciones

- **Modelo embebido + bloqueo optimista**: una escritura por operación; `@Version` con hasta 3
  reintentos ante modificaciones simultáneas.
- **Cloud Run escala a cero**: sin tráfico no consume CPU; la primera petición tras un rato
  inactivo tarda unos segundos (arranque en frío).
- **HTTPS detrás del proxy**: Cloud Run termina el TLS; la app usa
  `server.forward-headers-strategy: framework` para generar URLs `https://` (Swagger y `Location`).
- **Acceso a Atlas**: el cluster gratuito no admite conexión privada y Cloud Run no tiene IP de
  salida fija, así que la lista de IPs es `0.0.0.0/0`. Se mitiga con TLS, una contraseña de
  32 caracteres generada por Terraform, un usuario con permiso `readWrite` solo sobre la base
  `franchises` y la URI guardada en Secret Manager. En producción se usaría un cluster dedicado
  con conexión privada o una IP de salida fija (Cloud NAT).
- **Secretos**: ningún secreto está en el repositorio (`.env`, `*.tfvars` y el estado de
  Terraform están en `.gitignore`).

## Flujo de trabajo con Git

- Ramas `feature/*` por funcionalidad integradas en `main`.
- Commits con prefijo convencional: `feat:`, `fix:`, `test:`, `docs:`, `chore:`.

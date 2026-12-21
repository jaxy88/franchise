## Demo en la nube

| Recurso | URL |
|---|---|
| API | https://franchise-api-454no2zn4a-uc.a.run.app |
| Swagger | https://franchise-api-454no2zn4a-uc.a.run.app/swagger-ui.html |
| Salud | https://franchise-api-454no2zn4a-uc.a.run.app/actuator/health |

> Cloud Run escala a cero: la primera petición tras un rato sin uso puede tardar unos segundos.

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

### Pruebas

```bash
./gradlew test                # reporte: build/reports/jacoco/test/html/index.html
```

Pruebas unitarias con JUnit 5, Mockito y StepVerifier (servicios y reglas) y `@WebFluxTest` +
`WebTestClient` (controladores, validaciones y manejo de errores). No necesitan MongoDB.

### Postman

Importa `postman/Franchise-API.postman_collection.json` y
`postman/Franchise-API-Local.postman_environment.json`. Ajusta `baseUrl`
(`http://localhost:3080` en local o la URL de Cloud Run) y ejecuta las carpetas en orden:
las peticiones de creación guardan los ids automáticamente.

## Despliegue en la nube (Terraform + MongoDB Atlas + Google Cloud Run)

```
Cliente ──HTTPS──▶ Cloud Run (contenedor Docker de la API)
                        │  MONGODB_URI desde Secret Manager
                        ▼
                   MongoDB Atlas (cluster gratuito, GCP Iowa)
```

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

### Decisiones y limitaciones

- **Cloud Run escala a cero**: sin tráfico no consume CPU; la primera petición tras un rato
  inactivo tarda unos segundos (arranque en frío).
- **HTTPS detrás del proxy**: Cloud Run termina el TLS; la app usa
  `server.forward-headers-strategy: framework` para generar URLs `https://` (Swagger y `Location`).
- **Acceso a Atlas**: el cluster gratuito no admite conexión privada y Cloud Run no tiene IP de
  salida fija, así que la lista de IPs es `0.0.0.0/0`. Se mitiga con TLS, una contraseña de
  32 caracteres generada por Terraform, un usuario con permiso `readWrite` solo sobre la base
  `franchises` y la URI guardada en Secret Manager. En producción se usaría un cluster dedicado
  con conexión privada o una IP de salida fija (Cloud NAT).
- **Concurrencia**: cada cambio lee la franquicia, la modifica y la guarda con bloqueo optimista
  (`@Version`); ante un conflicto se reintenta hasta 3 veces.
- **Secretos**: ningún secreto está en el repositorio (`.env`, `*.tfvars` y el estado de
  Terraform están en `.gitignore`).
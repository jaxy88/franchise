## Ejecución local

### Opción A — Todo en Docker (API + MongoDB)
```bash
cp .env.example .env          # ajusta MONGO_ROOT_USER y MONGO_ROOT_PASSWORD
docker compose up -d --build
```
- API: http://localhost:3080 · Swagger: http://localhost:3080/swagger-ui.html
- Mongo del contenedor: `localhost:27018`
- Detener: `docker compose down` (agrega `-v` para borrar los datos)

### Opción B — Desde el IDE contra un Mongo propio
```bash
cp .env.example .env          # ajusta MONGODB_URI
./gradlew bootRun
```

### Pruebas
```bash
./gradlew test                # reporte: build/reports/jacoco/test/html/index.html
```

## Despliegue en la nube (Terraform + MongoDB Atlas + Google Cloud Run)

| Recurso | Dónde | Creado por |
|---|---|---|
| Cluster MongoDB (gratuito), usuario y lista de IPs | MongoDB Atlas | Terraform (`infra/terraform/atlas.tf`) |
| Registro de imágenes Docker | Artifact Registry | Terraform (`gcp.tf`) |
| Cadena de conexión (`MONGODB_URI`) | Secret Manager | Terraform (`gcp.tf`) |
| API (contenedor) | Cloud Run | Terraform (`gcp.tf`) |

### Requisitos
- Terraform ≥ 1.6, Docker y Google Cloud CLI (`gcloud`)
- Proyecto de Google Cloud con facturación activa
- Organización de MongoDB Atlas con una cuenta de servicio (Organization Access → Service Accounts, rol *Organization Project Creator*)

### Pasos
```bash
# 1. Credenciales (no se guardan en el repo)
gcloud auth login
gcloud auth application-default login
export MONGODB_ATLAS_CLIENT_ID=...
export MONGODB_ATLAS_CLIENT_SECRET=...

# 2. Variables
cp infra/terraform/terraform.tfvars infra/terraform/terraform.tfvars   # atlas_org_id y gcp_project_id

# 3. Desplegar (crea Atlas, registro y secreto → construye y sube la imagen → despliega Cloud Run)
./scripts/deploy-gcp.sh
```
Al terminar muestra la URL pública. Úsala como `baseUrl` en la colección de Postman.

- Ver la URL de nuevo: `terraform -chdir=infra/terraform output service_url`
- Nueva versión: vuelve a correr `./scripts/deploy-gcp.sh`
- Eliminar todo: `terraform -chdir=infra/terraform destroy`

### Decisiones y limitaciones
- **Cloud Run escala a cero**: sin tráfico no consume CPU; la primera petición tras un rato inactivo tarda unos segundos (arranque en frío).
- **Acceso a Atlas**: el cluster gratuito no admite conexión privada y Cloud Run no tiene IP de salida fija, así que la lista de IPs es `0.0.0.0/0`. Se mitiga con TLS, una contraseña de 32 caracteres generada por Terraform, un usuario con permiso `readWrite` solo sobre la base `franchises`, y la URI guardada en Secret Manager. En producción se usaría un cluster dedicado con conexión privada o una IP de salida fija (Cloud NAT).
- **Secretos**: ningún secreto está en el repositorio (`.env`, `*.tfvars` y el estado de Terraform están en `.gitignore`).

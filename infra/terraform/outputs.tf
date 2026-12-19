output "registry" {
  description = "Repositorio de imágenes (para docker push)"
  value       = local.registry
}

output "image" {
  description = "Imagen que despliega Cloud Run"
  value       = local.image
}

output "service_url" {
  description = "URL pública de la API (baseUrl de Postman)"
  value       = google_cloud_run_v2_service.api.uri
}

output "swagger_url" {
  description = "Swagger UI"
  value       = "${google_cloud_run_v2_service.api.uri}/swagger-ui.html"
}

output "atlas_cluster_host" {
  description = "Host del cluster de Atlas (sin credenciales)"
  value       = local.atlas_srv
}

output "mongodb_uri" {
  description = "URI completa con credenciales (terraform output -raw mongodb_uri)"
  value       = local.mongodb_uri
  sensitive   = true
}

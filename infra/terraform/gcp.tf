# ======================= Aplicación: Google Cloud Run =======================

# APIs necesarias del proyecto
resource "google_project_service" "apis" {
  for_each = toset([
    "run.googleapis.com",
    "artifactregistry.googleapis.com",
    "secretmanager.googleapis.com",
  ])
  service            = each.value
  disable_on_destroy = false
}

# Registro de imágenes Docker
resource "google_artifact_registry_repository" "images" {
  location      = var.gcp_region
  repository_id = var.service_name
  format        = "DOCKER"
  description   = "Imágenes de ${var.service_name}"

  depends_on = [google_project_service.apis]
}

locals {
  registry = "${var.gcp_region}-docker.pkg.dev/${var.gcp_project_id}/${google_artifact_registry_repository.images.repository_id}"
  image    = "${local.registry}/${var.service_name}:${var.image_tag}"
}

# Cadena de conexión de Atlas en Secret Manager
resource "google_secret_manager_secret" "mongodb_uri" {
  secret_id = "${var.service_name}-mongodb-uri"

  replication {
    auto {}
  }

  depends_on = [google_project_service.apis]
}

resource "google_secret_manager_secret_version" "mongodb_uri" {
  secret      = google_secret_manager_secret.mongodb_uri.id
  secret_data = local.mongodb_uri
}

# Identidad propia del servicio: solo puede leer su secreto
resource "google_service_account" "run" {
  account_id   = "${var.service_name}-run"
  display_name = "Cloud Run ${var.service_name}"
}

resource "google_secret_manager_secret_iam_member" "run_reads_uri" {
  secret_id = google_secret_manager_secret.mongodb_uri.id
  role      = "roles/secretmanager.secretAccessor"
  member    = "serviceAccount:${google_service_account.run.email}"
}

# Servicio de Cloud Run. La imagen debe existir en el registro antes de crearlo
# (el script hace un primer apply con -target para crear el registro, luego sube la imagen).
resource "google_cloud_run_v2_service" "api" {
  name                = var.service_name
  location            = var.gcp_region
  ingress             = "INGRESS_TRAFFIC_ALL"
  deletion_protection = false

  template {
    service_account = google_service_account.run.email

    scaling {
      min_instance_count = 0 # escala a cero: sin tráfico no cobra CPU
      max_instance_count = var.max_instances
    }

    containers {
      image = local.image

      ports {
        container_port = 8080
      }

      env {
        name  = "SPRING_PROFILES_ACTIVE"
        value = "prod"
      }
      env {
        name  = "SERVER_PORT"
        value = "8080"
      }
      env {
        name = "MONGODB_URI"
        value_source {
          secret_key_ref {
            secret  = google_secret_manager_secret.mongodb_uri.secret_id
            version = "latest"
          }
        }
      }

      resources {
        limits = {
          cpu    = "1"
          memory = "512Mi"
        }
        cpu_idle          = true
        startup_cpu_boost = true
      }

      # Spring Boot expone /actuator/health/readiness (management.endpoint.health.probes.enabled)
      startup_probe {
        http_get {
          path = "/actuator/health/readiness"
          port = 8080
        }
        initial_delay_seconds = 5
        period_seconds        = 5
        timeout_seconds       = 3
        failure_threshold     = 24
      }

      liveness_probe {
        http_get {
          path = "/actuator/health/liveness"
          port = 8080
        }
        period_seconds = 30
      }
    }
  }

  depends_on = [
    google_secret_manager_secret_version.mongodb_uri,
    google_secret_manager_secret_iam_member.run_reads_uri,
    mongodbatlas_database_user.app,
    mongodbatlas_project_ip_access_list.app,
  ]
}

# API pública (sin autenticación), para probarla con Postman
resource "google_cloud_run_v2_service_iam_member" "public" {
  name     = google_cloud_run_v2_service.api.name
  location = var.gcp_region
  role     = "roles/run.invoker"
  member   = "allUsers"
}

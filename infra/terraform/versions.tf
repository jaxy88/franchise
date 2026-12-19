terraform {
  required_version = ">= 1.6"

  required_providers {
    mongodbatlas = {
      source  = "mongodb/mongodbatlas"
      version = "~> 2.0"
    }
    google = {
      source  = "hashicorp/google"
      version = ">= 6.0"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.6"
    }
  }
}

# Credenciales de Atlas por variables de entorno (nunca en el código):
#   Cuenta de servicio (recomendado): MONGODB_ATLAS_CLIENT_ID y MONGODB_ATLAS_CLIENT_SECRET
#   o API keys:                        MONGODB_ATLAS_PUBLIC_API_KEY y MONGODB_ATLAS_PRIVATE_API_KEY
provider "mongodbatlas" {
  client_id     = var.atlas_client_id
  client_secret = var.atlas_client_secret
}

# Credenciales de Google: gcloud auth application-default login
provider "google" {
  project = var.gcp_project_id
  region  = var.gcp_region
}

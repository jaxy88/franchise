# ---------------- MongoDB Atlas ----------------
variable "atlas_client_id" {
  description = "Client ID de la cuenta de servicio de Atlas"
  type        = string
  sensitive   = true
}

variable "atlas_client_secret" {
  description = "Client Secret de la cuenta de servicio de Atlas"
  type        = string
  sensitive   = true
}

variable "atlas_org_id" {
  description = "ID de la organización de MongoDB Atlas (Organization Settings)"
  type        = string
}

variable "atlas_project_name" {
  description = "Nombre del proyecto que se crea en Atlas"
  type        = string
  default     = "franchise-api"
}

variable "atlas_cluster_name" {
  description = "Nombre del cluster gratuito (M0)"
  type        = string
  default     = "franchise-cluster"
}

variable "atlas_backing_provider" {
  description = "Nube donde Atlas aloja el cluster gratuito: GCP, AWS o AZURE"
  type        = string
  default     = "GCP"
}

variable "atlas_region" {
  description = "Región de Atlas (CENTRAL_US = Iowa, la misma zona que us-central1 de Cloud Run). Con AWS usa US_EAST_1."
  type        = string
  default     = "CENTRAL_US"
}

variable "atlas_allowed_cidr" {
  description = "IPs que pueden conectarse a Atlas. Cloud Run no tiene IP de salida fija, por eso 0.0.0.0/0 (ver README)."
  type        = string
  default     = "0.0.0.0/0"
}

variable "db_name" {
  description = "Base de datos de la aplicación"
  type        = string
  default     = "franchises"
}

variable "db_username" {
  description = "Usuario de base de datos de la aplicación (solo readWrite sobre db_name)"
  type        = string
  default     = "franchise_app"
}

# ---------------- Google Cloud ----------------
variable "gcp_project_id" {
  description = "ID del proyecto de Google Cloud (con facturación activa)"
  type        = string
}

variable "gcp_region" {
  description = "Región de Cloud Run y Artifact Registry"
  type        = string
  default     = "us-central1"
}

variable "service_name" {
  description = "Nombre del servicio de Cloud Run y del repositorio de imágenes"
  type        = string
  default     = "franchise-api"
}

variable "image_tag" {
  description = "Tag de la imagen Docker a desplegar"
  type        = string
  default     = "latest"
}

variable "max_instances" {
  description = "Máximo de instancias de Cloud Run (limita el costo)"
  type        = number
  default     = 2
}

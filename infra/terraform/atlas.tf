# ======================= Persistencia: MongoDB Atlas =======================

resource "mongodbatlas_project" "this" {
  name   = var.atlas_project_name
  org_id = var.atlas_org_id
}

# Cluster gratuito (M0). Solo se permite uno por proyecto.
resource "mongodbatlas_advanced_cluster" "this" {
  project_id   = mongodbatlas_project.this.id
  name         = var.atlas_cluster_name
  cluster_type = "REPLICASET"

  replication_specs = [
    {
      region_configs = [
        {
          electable_specs = {
            instance_size = "M0"
          }
          provider_name         = "TENANT"
          backing_provider_name = var.atlas_backing_provider
          region_name           = var.atlas_region
          priority              = 7
        }
      ]
    }
  ]
}

# Contraseña generada por Terraform (sin caracteres especiales: va dentro de la URI)
resource "random_password" "db" {
  length  = 32
  special = false
}

# Usuario de la app: solo lectura/escritura sobre su base, nada más
resource "mongodbatlas_database_user" "app" {
  project_id         = mongodbatlas_project.this.id
  username           = var.db_username
  password           = random_password.db.result
  auth_database_name = "admin"

  roles {
    role_name     = "readWrite"
    database_name = var.db_name
  }

  scopes {
    name = mongodbatlas_advanced_cluster.this.name
    type = "CLUSTER"
  }
}

resource "mongodbatlas_project_ip_access_list" "app" {
  project_id = mongodbatlas_project.this.id
  cidr_block = var.atlas_allowed_cidr
  comment    = "Cloud Run (sin IP de salida fija)"
}

locals {
  # mongodb+srv://franchise-cluster.xxxxx.mongodb.net
  atlas_srv = mongodbatlas_advanced_cluster.this.connection_strings.standard_srv

  # URI completa con credenciales → se guarda en Secret Manager, nunca en el repo
  mongodb_uri = format(
    "%s/%s?retryWrites=true&w=majority&appName=%s",
    replace(local.atlas_srv, "mongodb+srv://", "mongodb+srv://${var.db_username}:${random_password.db.result}@"),
    var.db_name,
    var.service_name
  )
}

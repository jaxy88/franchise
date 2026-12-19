Tarea
Franquicias
Se requiere construir un API para manejar una lista de franquicias. Una franquicia se
compone por un nombre y un listado de sucursales y, a su vez, una sucursal está
compuesta por un nombre y un listado de productos ofertados en la sucursal. Un
producto se componente de un nombre y una cantidad de stock.
Criterios de Aceptación
1. El proyecto debe ser desarrollado en Spring Boot.
2. Exponer endpoint para agregar una nueva franquicia.
3. Exponer endpoint para agregar una nueva sucursal a una franquicia.
4. Exponer endpoint para agregar un nuevo producto a una sucursal.
5. Exponer endpoint para eliminar un nuevo producto a una sucursal.
6. Exponer endpoint para modificar el stock de un producto.
7. Exponer endpoint que permita mostrar cual es el producto que más stock tiene por
sucursal para una franquicia puntual. Debe retornar un listado de productos que
indique a que sucursal pertenece.
8. Utilizar sistemas de persistencia de datos como Redis, MySql, MongoDB, Dynamo
en algún proveedor de Nube. Queda abierto a libre escogencia.

Puntos extra
• Plus si se empaqueta la aplicación con Docker.
• Plus si utiliza programación funcional, reactiva. Queda abierto a libre escogencia.
• Plus si se expone endpoint que permita actualizar el nombre de una franquicia.
• Plus si se expone endpoint que permita actualizar el nombre de una sucursal.
• Plus si se expone endpoint que permita actualizar el nombre de un producto.
• Plus si se aprovisiona la persistencia de datos con infraestructura como código
como Terraform, Cloudformation, etc. Queda a libre escogencia.
• Plus si toda la solución se despliega en la nube.

Notas Importantes:
• Se tendrá en cuenta el flujo de trabajo usando git, la prueba debe ser presentada en
algún repositorio de código con acceso público, por ejemplo: GitHub, BitBucket, etc.
• Se debe incluir documentación que permita entender como desplegar la aplicación
desde un entorno local. Se sugiere utilizar un archivo README.md.


atlas_org_id   = "6178ccd161f3016e0ae8a292"
gcp_project_id = "franchise-api-518219"

gcloud auth login
gcloud auth application-default login
gcloud config set project franchise-api-518219

export MONGODB_ATLAS_CLIENT_ID="mdb_sa_id_6b26db2afa7ebb0f224eba7c"
export MONGODB_ATLAS_CLIENT_SECRET="mdb_sa_sk_xN0fdwaD3Qvj66L2sfvDQC5EcLOK3YQi3T0BYFei"


export TF_VAR_atlas_client_id="mdb_sa_id_..."
export TF_VAR_atlas_client_secret="mdb_sa_sk_..."
env | grep TF_VAR_          # debe mostrar las dos
terraform plan

Outputs:

atlas_cluster_host = "mongodb+srv://franchise-cluster.ci400nw.mongodb.net"
image = "us-central1-docker.pkg.dev/franchise-api-518219/franchise-api/franchise-api:latest"
mongodb_uri = <sensitive>
registry = "us-central1-docker.pkg.dev/franchise-api-518219/franchise-api"
service_url = "https://franchise-api-454no2zn4a-uc.a.run.app"
swagger_url = "https://franchise-api-454no2zn4a-uc.a.run.app/swagger-ui.html"

✅ API desplegada: https://franchise-api-454no2zn4a-uc.a.run.app
   Swagger: https://franchise-api-454no2zn4a-uc.a.run.app/swagger-ui.html
   Salud:   https://franchise-api-454no2zn4a-uc.a.run.app/actuator/health

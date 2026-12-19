# ---------- Etapa 1: compilar el jar con Gradle ----------
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# Primero solo los archivos de Gradle: la descarga de dependencias queda en caché
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null 2>&1 || true

# Luego el código (las pruebas se corren en el pipeline o con ./gradlew test, no en la imagen)
COPY src src
RUN ./gradlew bootJar -x test --no-daemon

# ---------- Etapa 2: imagen final, solo JRE ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Usuario sin privilegios
RUN groupadd --system spring && useradd --system --gid spring --no-create-home spring

# build.gradle genera build/libs/app.jar (bootJar { archiveFileName = 'app.jar' })
COPY --from=build /app/build/libs/app.jar app.jar

USER spring
ENV SERVER_PORT=8080 \
    SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]

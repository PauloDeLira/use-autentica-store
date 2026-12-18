# --- Build stage ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# --- Run stage ---
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
# Instancia free do Render: 512 MB e um nucleo. Sem teto o metaspace cresce sem
# limite e a JVM pode estourar a memoria do container. SerialGC custa menos que
# o G1 nesse tamanho. Nao encurta o boot: medido, a diferenca ficou no ruido.
# Numa linha so de proposito: o arquivo esta em CRLF e continuacao com \ quebra.
ENTRYPOINT ["java", "-XX:+UseSerialGC", "-Xms128m", "-Xmx192m", "-XX:MaxMetaspaceSize=192m", "-jar", "app.jar"]

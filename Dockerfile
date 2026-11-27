# Imagem de qualquer aplicação do repositório: docker build --build-arg MODULO=gestao-planos .
# ---------- etapa 1: compilação (Maven + JDK 21), com cache do repositório Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
ARG MODULO
WORKDIR /app
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -pl ${MODULO} -am package -DskipTests

# ---------- etapa 2: execução (JRE 21) ----------
FROM eclipse-temurin:21-jre
ARG MODULO
WORKDIR /app
COPY --from=build /app/${MODULO}/target/${MODULO}.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

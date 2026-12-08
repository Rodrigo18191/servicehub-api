# ---------- estágio 1: build com Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Dependências primeiro: ficam em cache enquanto o pom.xml não mudar
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src ./src
RUN mvn -q -B -DskipTests package

# ---------- estágio 2: só o JRE e o .jar ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# curl para o healthcheck do compose; usuário sem privilégios para rodar a API
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --create-home servicehub

COPY --from=build /app/target/*.jar app.jar
USER servicehub

ENV TZ=America/Sao_Paulo
EXPOSE 8090
ENTRYPOINT ["java", "-Duser.timezone=America/Sao_Paulo", "-jar", "app.jar"]

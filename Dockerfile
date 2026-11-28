# Etapa 1: compila e gera o .jar
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package -DskipTests

# Etapa 2: imagem leve só com o Java para rodar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/biblioteca_2.jar app.jar
# A Railway define a variável PORT; a aplicação lê com server.port=${PORT:8080}
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

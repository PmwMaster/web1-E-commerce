# Etapa 1: Build da aplicação com Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src
RUN mvn -q clean package -DskipTests

# Etapa 2: Apache Tomcat 9 (javax.servlet)
FROM tomcat:9.0-jdk17-temurin

RUN rm -rf /usr/local/tomcat/webapps/*

# Publica na raiz: http://localhost:8080/
COPY --from=build /app/target/loja-web-sessao.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY eureka-server eureka-server
COPY api-gateway api-gateway
COPY auth-service auth-service
COPY ms-usuarios ms-usuarios
COPY ms-catalogo ms-catalogo
COPY ms-pedidos ms-pedidos
COPY ms-pagos ms-pagos
COPY ms-contenido ms-contenido
RUN mvn -B -DskipTests package
FROM eclipse-temurin:21-jre AS eureka-server
COPY --from=build /src/eureka-server/target/eureka-server-1.0.0.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
FROM eclipse-temurin:21-jre AS api-gateway
COPY --from=build /src/api-gateway/target/api-gateway-1.0.0.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
FROM eclipse-temurin:21-jre AS auth-service
COPY --from=build /src/auth-service/target/auth-service-1.0.0.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
FROM eclipse-temurin:21-jre AS ms-usuarios
COPY --from=build /src/ms-usuarios/target/ms-usuarios-1.0.0.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
FROM eclipse-temurin:21-jre AS ms-catalogo
COPY --from=build /src/ms-catalogo/target/ms-catalogo-1.0.0.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
FROM eclipse-temurin:21-jre AS ms-pedidos
COPY --from=build /src/ms-pedidos/target/ms-pedidos-1.0.0.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
FROM eclipse-temurin:21-jre AS ms-pagos
COPY --from=build /src/ms-pagos/target/ms-pagos-1.0.0.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
FROM eclipse-temurin:21-jre AS ms-contenido
COPY --from=build /src/ms-contenido/target/ms-contenido-1.0.0.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q clean package -DskipTests
COPY sql-gateway/pom.xml ./sql-gateway/
COPY sql-gateway/src ./sql-gateway/src
RUN mvn -q -f sql-gateway/pom.xml clean package -DskipTests

FROM tomcat:10.1-jdk17
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/ch07cart.war /usr/local/tomcat/webapps/ROOT.war
COPY --from=build /app/sql-gateway/target/sql-gateway.war /usr/local/tomcat/webapps/sql-gateway.war
EXPOSE 8080
CMD ["catalina.sh", "run"]

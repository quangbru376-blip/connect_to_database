# Stage 1: Build WAR with Maven and JDK 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Run on Tomcat 10.1 (Servlet 6.0 / Jakarta EE 10) with JDK 21
FROM tomcat:10.1-jdk21-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/ch02email.war /usr/local/tomcat/webapps/ROOT.war
COPY --from=build /app/target/ch02email/WEB-INF/lib/postgresql-*.jar /usr/local/tomcat/lib/

EXPOSE 8080
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && catalina.sh run"]

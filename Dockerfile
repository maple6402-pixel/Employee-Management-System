FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /src/employee_management_app
COPY employee_management_app/pom.xml .
COPY employee_management_app/src ./src
COPY employee_management_frontend /src/employee_management_frontend
RUN mvn -B -ntp package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/employee_management_app/target/employee_management_app-*.jar /app/app.jar
USER 10001
ENV SPRING_PROFILES_ACTIVE=render
EXPOSE 10000
ENTRYPOINT ["java","-Xmx240m","-XX:ActiveProcessorCount=2","-jar","/app/app.jar"]

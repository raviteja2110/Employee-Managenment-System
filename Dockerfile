FROM azul/zulu-openjdk:21-jre

WORKDIR /app

COPY target/EmployeeManagementSystem-0.0.1.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

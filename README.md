# Employee Management System

[Live demo](https://employee-management-6402.onrender.com) · [Download complete project](https://github.com/maple6402-pixel/Employee-Management-System/archive/refs/heads/main.zip) · [Runnable JAR](https://github.com/maple6402-pixel/Employee-Management-System/raw/refs/heads/main/employee-management-system.jar)

Register or sign in to manage a private employee directory. Add, edit and remove employees, search by name, role or email, and filter by department and status.

Choose **Code > Download ZIP** for the source and runnable JAR together.
Keep employee_management_app and employee_management_frontend side by side.
Spring Boot packages the HTML, CSS and JavaScript during the Maven build. No Node installation required.

## Windows quick start
Install JDK 17 or 21. Extract the entire archive. Open PowerShell in the extracted directory.

    java -version
    java -jar employee-management-system.jar

Open http://localhost:8080 and choose Create a manager account. Each account manages its own directory.
Use an email and a password of at least 8 characters (maximum 72 UTF-8 bytes).
Add an employee, edit their status, search or filter, then sign out.
Ctrl+C stops the app. Start from the same folder each time to retain the local H2 database in data/.
Do not share data/ or store real employee information in a demo.

## Build from source
Use a full JDK. The first build needs internet access.

    cd employee_management_app
    .\mvnw.cmd clean package
    java -jar target\employee_management_app-0.0.1-SNAPSHOT.jar

On macOS or Linux use sh mvnw clean package and forward slashes.
In Eclipse use File > Import > Maven > Existing Maven Projects and select employee_management_app.
Run com.excelr.Application. Rebuild after frontend changes.
The working directory determines which local H2 file is used.

## MySQL option
Start MySQL on localhost port 3306. In MySQL create a dedicated schema and grant your local app account permissions on that schema.

    CREATE DATABASE employee_db CHARACTER SET utf8mb4;

In PowerShell from the extracted root, with the H2 app stopped, run

    $env:DB_USER = Read-Host "MySQL username"
    $env:DB_PASSWORD = [System.Net.NetworkCredential]::new("",(Read-Host "MySQL password" -AsSecureString)).Password
    java -jar employee-management-system.jar --spring.profiles.active=mysql

Hibernate creates or updates tables at startup. H2 and MySQL hold separate records.
Register again on the new database. Use a fresh database for development.
Local demo only. Registration is open, and the server listens on loopback.

## Deploy Spring Boot on Render

[Open the Render Blueprint](https://dashboard.render.com/blueprint/new?repo=https://github.com/maple6402-pixel/Employee-Management-System)

Select the main branch and review both free resources before deploying. The Dockerfile builds the Java API and frontend together. The render profile listens on the assigned PORT and uses the database settings supplied by render.yaml. The health check uses the login page at /.

The free web service can sleep when idle. Render free PostgreSQL expires after 30 days. Export any needed demo data before expiration. This starts an empty PostgreSQL database separate from local H2, MySQL and the previous hosted demo. Register a new test account and use fictional records only.

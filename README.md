# Grove — Employee management

[Download Grove.zip](https://github.com/maple6402-pixel/Employee-Management-System/releases/download/v1.0.0/Grove.zip) · [Runnable JAR](https://github.com/maple6402-pixel/Employee-Management-System/releases/download/v1.0.0/grove.jar)

Register or sign in to manage a private employee directory. Add, edit and remove employees, search by name, role or email, and filter by department and status.

Use the release ZIP for the quick start. GitHub’s Code > Download ZIP contains source only. Follow **Build from source** if you cloned the repository.
Keep employee_management_app and employee_management_frontend side by side.
Spring Boot packages the HTML, CSS and JavaScript during the Maven build. No Node installation required.

## Windows quick start
Install JDK 17 or 21. Extract the entire archive. Open PowerShell in the extracted directory.

    java -version
    java -jar grove.jar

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
    java -jar grove.jar --spring.profiles.active=mysql

Hibernate creates or updates tables at startup. H2 and MySQL hold separate records.
Register again on the new database. Use a fresh database for development.
Local demo only. Registration is open, and the server listens on loopback.

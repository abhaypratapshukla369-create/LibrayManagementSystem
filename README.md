# Library Management System (Java + JavaFX + MySQL)

A starter college project designed to open in VS Code and extend file-by-file.

## Included
- Java 21 and Maven
- JavaFX desktop interface
- MySQL database through JDBC
- Book add, update, delete and search
- Student registration and listing
- Issue and return books
- OOP examples: encapsulation, inheritance, abstraction, interfaces, overriding and overloading
- Separate Swing demonstration
- Separate legacy Applet example (not part of the runnable application)

## Requirements
1. JDK 21
2. VS Code with **Extension Pack for Java** and **Maven for Java**
3. MySQL Server and MySQL Workbench
4. Internet connection on the first Maven build to download dependencies

## Database setup
1. Open MySQL Workbench and connect to your local MySQL Server.
2. Open `database/library.sql`.
3. Execute the complete script (lightning icon).
4. Open `src/main/java/com/library/database/DBConnection.java`.
5. Set `DB_USER` and `DB_PASSWORD` to your local MySQL username and password.
   - Default username is often `root`.
   - Do not share your database password or upload it to GitHub.

The application also creates the required tables when it connects, but running the SQL file first is recommended.

## Run in VS Code
1. Extract the ZIP file.
2. In VS Code choose **File > Open Folder** and select the extracted `LibraryManagementSystem` folder (the folder containing `pom.xml`).
3. Wait for Java and Maven projects to load.
4. Open Terminal > New Terminal.
5. Run:

```bash
mvn clean javafx:run
```

If `mvn` is not recognized, install Maven and add its `bin` folder to PATH, or use the Maven view in VS Code.

## First use
- Add at least one book in the **Books** tab.
- Add a student in the **Students** tab.
- In **Issue / Return**, enter the book ID and student ID and click Issue.
- To return a book, enter the issue record ID and click Return.

## Notes
- This is a learning starter, not production-ready library software.
- The applet source is intentionally outside Maven's source folder. Java Applets were removed from modern Java/browser workflows and cannot be run as a normal modern desktop application. It is included only to explain the historical concept.
- The Swing demo is a separate window opened from the JavaFX dashboard.
- Enhance authentication, validation, reports, fine policies and security before real deployment.

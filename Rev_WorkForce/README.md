    # Rev_WorkForce

A comprehensive Workforce Management System built with Java. This application provides a console-based interface for managing employees and organizational workflows, featuring role-based access control for Admins, Managers, and Employees.

## Features

- **Role-Based Authentication**: Secure login system handling different user roles.
  - **Admin**: Full system access (specific references to `AdminMenu`).
  - **Manager**: Management capabilities (specific references to `ManagerMenu`).
  - **Employee**: User-specific features (specific references to `EmployeeMenu`).
- **Data Persistence**: Uses MySQL for reliable data storage.
- **Console Interface**: Interactive command-line interface for ease of use.

## Technlogy Stack

- **Language**: Java 21
- **Build Tool**: Maven
- **Database**: MySQL 8.0
- **Testing**: JUnit 5, Mockito

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 21
- Maven
- MySQL Server

### Database Setup

1.  Create a MySQL database named `RevWorkForce`.
2.  Import the database schema (if provided in SQL files) or ensure the necessary tables are created.
3.  Configure your database credentials in `src/main/java/org/example/config/DBConfig.java`:
    ```java
    public static final String URL = "jdbc:mysql://localhost:3306/RevWorkForce?useSSL=false&serverTimezone=UTC";
    public static final String USER = "your_username";     
    public static final String PASSWORD = "your_password"; 
    ```

### Installation & Build

1.  Clone the repository:
    ```bash
    git clone <repository-url>
    ```
2.  Navigate to the project directory:
    ```bash
    cd Rev_WorkForce
    ```
3.  Build the project using Maven:
    ```bash
    mvn clean install
    ```

### Running the Application

Run the main class from the root of the project:

```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

*Or run the `org.example.Main` class directly from your IDE.*

## Usage

1.  Launch the application.
2.  Enter your registered email and password when prompted.
3.  Navigate through the presented menu options based on your assigned role.




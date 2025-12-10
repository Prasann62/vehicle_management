# Decentralized Trust Management in WSN Using Blockchain

A Java Swing desktop application for blockchain-based trust management in Vehicular Ad-hoc Networks (VANET).

## Features

- **User Registration** - Register with name, username, password, and secret key
- **Secure 3-Factor Login** - Authenticate using username + password + secret key
- **Node Dashboard** - Visual representation of 4 network nodes with status
- **Real-time Status** - Track active/inactive nodes in the network
- **Turn Off** - Reset all nodes to inactive state

## Prerequisites

- **Java JDK 8+** - [Download](https://www.oracle.com/java/technologies/javase-downloads.html)
- **MySQL Server 5.7+** - [Download](https://dev.mysql.com/downloads/mysql/)
- **Maven 3.6+** (optional) - [Download](https://maven.apache.org/download.cgi)

## Database Setup

1. Start MySQL Server
2. Open MySQL command line or workbench
3. Run the schema script:

```sql
source sql/schema.sql;
```

Or execute manually:
```sql
CREATE DATABASE IF NOT EXISTS block_chain;
USE block_chain;

CREATE TABLE register (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    uname VARCHAR(50) UNIQUE NOT NULL,
    pass VARCHAR(255) NOT NULL,
    skey VARCHAR(100) NOT NULL,
    s INT DEFAULT 0
);
```

## Configuration

Update database credentials in `src/blockchain/Db.java` if needed:
```java
private static final String URL = "jdbc:mysql://localhost:3306/block_chain";
private static final String USER = "root";
private static final String PASSWORD = "root";
```

## Running the Application

### Option 1: Using Maven
```bash
mvn compile exec:java -Dexec.mainClass="blockchain.Main"
```

### Option 2: Manual Compilation
```bash
# Compile
javac -cp "mysql-connector-java-8.0.33.jar" -d out src/blockchain/*.java

# Run
java -cp "out;mysql-connector-java-8.0.33.jar" blockchain.Main
```

### Option 3: Using an IDE
1. Open the project in NetBeans/Eclipse/IntelliJ
2. Add MySQL Connector JAR to classpath
3. Run `Main.java`

## Project Structure

```
blockchain-trust-wsn/
├── src/blockchain/
│   ├── Main.java      # Entry point
│   ├── Login.java     # User authentication
│   ├── Register.java  # User registration
│   ├── Home.java      # Node dashboard
│   └── Db.java        # Database utility
├── sql/
│   └── schema.sql     # Database schema
├── pom.xml            # Maven config
└── README.md
```

## Screenshots

### Main Menu
- Register, Login, Turn Off, Dashboard buttons
- Gradient blue background

### Dashboard
- 4 Network nodes with visual indicators
- User table with status (Ready/Not Ready)
- Active node counter

## Technology Stack

- **Frontend**: Java Swing
- **Backend**: JDBC
- **Database**: MySQL
- **Build**: Maven

## License

This project is for educational purposes - Decentralized Trust Management in WSN Using Blockchain.

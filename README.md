# IT1901 - Group 10

[Open repository in eclipse che](https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2510.git?new)

This repository contains our project work for IT1901 in fall 2025. The goal is to develop an application called **Kortkompis**, using a client-server architecture with shared domain logic. 

For more information about the application, visit [project README.md](kortkompis\README.md)

## Repository structure 
- `kortkompis/` – the coding project, set up as a Maven multi-module project.
  - `kortkompis-client/` – the client application (JavaFX GUI).
  - `kortkompis-server/` – the server component.
  - `kortkompis-common/` – shared code (domain logic, models, utilities).
- `docs/` – project documentation.
  - `release1/` – documentation for the first delivery.
- `README.md` – this file.
- `.gitignore` – configuration for excluded files.

## Requirements
- **Java**: version 21 or higher (tested with 23.0.1)
- **Maven**: version 3.9 or higher (tested with 3.9.11) 
- Additional dependencies are specified in each module’s `pom.xml`

## Build and Run
The project is configured with **Maven**. From the `kortkompis/` root folder:

- Build the entire project:
  ```bash
  mvn install

  #Run the client application:
  mvn javafx:run -f kortkompis-client/pom.xml
  
  #Run tests (at least one test is included):
  mvn test
  ```





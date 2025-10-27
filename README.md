# IT1901 - Group 10

[Open repository in eclipse che](https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2510.git?new)

This repository contains our project work for IT1901 in fall 2025. The goal is to develop an application called **Kortkompis**, using a client-server architecture with shared domain logic. 

For more information about the application, visit [project README.md](kortkompis\README.md)

## Repository structure 
- `.github/` – GitHub configuration files and workflows(mostly templates).
- `.vscode/` – workspace settings for VS Code.
- `docs/` – project documentation.
  - `assets/` – documentation resources.
  - `release1/` – documentation for the first delivery.
  - `release2/` – documentation for the second delivery.
  - `user-stories.md` – user stories.
- `kortkompis/` – the coding project, set up as a Maven multi-module project.
  - `kortkompis-client-core/` – the application layer (domain logic, models, utilities).
  - `kortkompis-client-persistence/` – the data layer responsible for data.
  - `kortkompis-client-ui/` – the presentation layer (JavaFX GUI).
  - `checkstyle-suppressions.xml` – rules for code-style suppression.
  - `pom.xml` – Maven parent configuration for all kortompis modules.
  - `README.md` – project readme.
- `.editorconfig` – shared code-style configuration. 
- `.gitignore` – configuration for excluded files. 
- `devfile.yaml` – Eclipse Che workspace configuration.
- `README.md` – this file.

## Requirements
- **Java**: version 21 or higher (tested with 23.0.1)
- **Maven**: version 3.9 or higher (tested with 3.9.11) 
- **Docker**: Docker Engine API-compatible container runtime (tested with Docker Engine on Linux and OrbStack on macOS)
- Additional dependencies are specified in each module’s `pom.xml`

## Build and Run
The project is configured with **Maven**. From the `kortkompis/` root folder:

```bash
mvn install

# Run the client application:
mvn javafx:run -f kortkompis-client-ui/pom.xml

# Run the REST API
mvn quarkus:dev -pl kortkompis-server

# Run tests:
mvn verify
```

The Swagger UI for the REST API will be available at http://localhost:8080/q/swagger-ui/

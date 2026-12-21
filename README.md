# Kortkompis

Play the Norwegian card game *Idiot* with up to four players. Create a lobby, invite friends to join and take turns trying to empty your hand. Our IT1901 team built Kortkompis in autumn 2025 using JavaFX, Quarkus and PostgreSQL.

[Game overview and interface sketch](kortkompis/README.md) · [User stories](docs/user-stories.md) · [Client–server sequence diagram](docs/release3/sequence-diagram.md)

## Architecture

The JavaFX client sends moves to the REST API. The server applies the game rules and returns the state each player can see.

| Maven module | Responsibility |
| --- | --- |
| [Client UI](kortkompis/kortkompis-client-ui) | JavaFX screens for accounts, lobbies and gameplay |
| [Client core](kortkompis/kortkompis-client-core) | Communication with the REST API |
| [Common](kortkompis/kortkompis-common) | Shared request and response types |
| [Server](kortkompis/kortkompis-server) | REST endpoints, application services and persistence |
| [Server core](kortkompis/kortkompis-server-core) | Card game rules and state transitions |

See the [class diagram](docs/release3/class-diagram.md) and [package diagram](docs/release3/package-diagram.md) for more detail.

## Build and run

Use Java 21, Maven 3.9 or later and a running Docker-compatible container runtime. From the repository root, build the modules and start the server.

```sh
cd kortkompis
mvn install
mvn quarkus:dev -pl kortkompis-server
```

Open a second terminal at the repository root to start the client.

```sh
cd kortkompis
mvn javafx:run -f kortkompis-client-ui/pom.xml
```

The server exposes [Swagger UI](http://localhost:8080/q/swagger-ui/) in development mode. Run `mvn verify` from the `kortkompis` directory to check the project.

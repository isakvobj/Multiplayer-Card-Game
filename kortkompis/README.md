# App description

The app "Kortkompis" will be an online card game hub with competitive features
that will allow users to play against each other. The app will at least have one
card game and the first one we plan to implement is the game *Shithead* or
*Idiot* in norwegian.

________________________________________________________________________________________________________________________________________________________________________

<img src="../docs/assets/screenshot.png" alt="Screenshot" width="500">

*This is a sketch of a possible screenshot during a game of shithead. Each user
will have this type of interface with their respective hand. One important note
is that this interface can not have more then 4 players*
________________________________________________________________________________________________________________________________________________________________________

The user stories further illustrate how the app will be
used: [view the user stories](../docs/user-stories.md)

## Architecture

This architecture diagram illustrates the three main layers of the application:
the presentation layer, the application layer, and the data layer.

The application is currently only client-based. The presentation layer is
currently a client based on
JavaFX ([kortkompis-client-ui](kortkompis-client-ui)). The application layer
contains
the core business logic and rules of the
application ([kortkompis-client-core](kortkompis-client-core)). The data layer
is responsible for data
persistence ([kortkompis-client-persistence](kortkompis-client-persistence)) and
implements interfaces defined in the application layer.

The application layer is designed to be extensible and UI-agnostic, allow for
migrating to a client-server model in the future.

The diagram below illustrates a high-level overview of the client architecture:

```mermaid
graph TD
    A[Client UI]
    B[Client Core]
    C[Client Persistence]
    A -->|Uses| B
    A -->|Initializes| C
    B -->|Responds to| A
    B -->|Interacts with| C
    C -->|Provides data to| B    
```

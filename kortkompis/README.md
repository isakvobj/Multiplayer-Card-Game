# App description

The app "Kortkompis" will be an online card game platform, where users will have the possibility of playing cards with friends and enjoing competitive features. The first card game we currently are in progress of implementing is *Shithead* or *Idiot* in norwegian.

## Shithead

In *Shithead* players take turns placing cards according to specific rules. The goal is to get rid of all their cards. Kortkompis must therefore have logic that enforces these rules and handles edge cases and turns. 

To try to recreate the physical card play ecxperience, the game interface of *Shithead* wil present a table with different card piles. Each player will see their own hand, with up to four players supported per match. This is illustrated in the screenshot below:

<p align="center">
  <img src="../docs/assets/screenshot.png?raw=true" alt="Screenshot" width="500">
</p>

*Sketch of a potential in-game screen during a match of shithead. Here it is oystberns turn. If he cant place an allowed card on the main pile he needs to draw the whole pile*


## Player progression and ranking system

Kortkompis will include systems for player progression, profiles and rankings to support both casual social play and more competitive gameplay. These systems make it easy to play with friends, follow your own progress, and compare performance against others over time.


________________________________________________________________________________________________________________________________________________________________________
To keep track of the functionality we need to add, we have created [user stories](https://git.ntnu.no/IT1901-2025-groups/gr2510/pull/docs/user-stories.md) which describe specific use cases of the app we want to support.
_____________________________________________________________________________________________________________________________________________________________________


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

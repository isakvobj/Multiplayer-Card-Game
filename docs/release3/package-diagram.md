## Package diagram

```mermaid
graph TD
    clientui[Client UI]
    clientcore[Client Core]
    common[Common]
    server[Server]
    servercore[Server core]

    clientui -->|Uses| clientcore
    clientui -->|Uses shared models from| common
    clientcore -->|Uses shared models from| common
    clientcore -->|REST API calls to| server

    server -->|Delegates logic to| servercore
    server -->|Uses shared models from| common
    servercore -->|Uses shared models from| common

    clientcore -->|Responds to| clientui
    server -->|Responds to| clientcore
    servercore -->|Returns data to| server
```
This package diagram shows the high-level architecture of Kortkompis. It shows the module dependencies and how the the components are organized and interact with eachother. 

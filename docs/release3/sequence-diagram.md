## Sequence diagram

```mermaid
sequenceDiagram
    autonumber

    participant UI as Client UI (JavaFX Controllers)
    participant CC as Client Core (ClientHandler / Retrofit RestService)
    participant RES as Server REST Resources (AuthResource, LobbyResource)
    participant SVC as Server Services (AuthService, GameLobbyService, TokenService)
    participant PERS as Persistence (Repositories / Entities)
    participant CORE as Game Core (server-core Game)

    note over UI,RES: Request/response DTOs live in kortkompis-common (e.g., AuthLoginRequest, AuthRegisterRequest, AuthResponse, MoveRequest, UserGameState, GameLobby)

    note over UI,CC: Registration flow
        UI->>CC: register(username, password, confirmPassword)
        CC->>RES: POST /auth/register (AuthRegisterRequest)
        RES->>SVC: AuthService.newUser(username, password, confirmPassword)
        SVC->>SVC: hashPassword (Argon2)
        SVC->>PERS: UserRepository.persistAndFlush(UserEntity)
        PERS-->>SVC: UserEntity
        RES->>SVC: TokenService.issueAccessToken(UserEntity)
        SVC-->>RES: JWT accessToken
        RES-->>CC: 201 AuthResponse{accessToken}
        CC->>CC: store token
        CC-->>UI: success (UI navigates back to login)

    note over UI,CC: Login flow
        UI->>CC: login(username, password)
        CC->>RES: POST /auth/login (AuthLoginRequest)
        RES->>SVC: AuthService.login(username, password)
        SVC->>PERS: UserRepository.findByUsername(username)
        PERS-->>SVC: UserEntity | null
        SVC->>SVC: Argon2.verify(storedHash, password)
        RES->>SVC: TokenService.issueAccessToken(UserEntity)
        SVC-->>RES: JWT accessToken
        RES-->>CC: 200 AuthResponse{accessToken}
        CC->>CC: store token
        CC-->>UI: success (UI opens main and sets UserData(username, token))

    note over UI,CORE: Game and lobby flow ('authenticated Authorization: Bearer <token>')

        note over UI,RES: Create lobby
        UI->>CC: createLobby()
        CC->>RES: POST /lobbies
        RES->>SVC: AuthService.getUser(SecurityContext)
        SVC->>PERS: UserRepository.findById(sub from JWT)
        PERS-->>SVC: UserEntity
        RES->>SVC: GameLobbyService.createLobby(user)
        SVC->>PERS: GameLobbyRepository.persist(lobby with owner=user)
        PERS-->>SVC: GameLobbyEntity
        SVC-->>RES: GameLobbyEntity
        RES-->>CC: 201 GameLobby
        CC-->>UI: lobby created

        note over UI,RES: Join lobby
        UI->>CC: joinLobby(lobbyId)
        CC->>RES: POST /lobbies/{id}/join
        RES->>SVC: AuthService.getUser(SecurityContext)
        RES->>SVC: GameLobbyService.joinLobby(user, id)
        SVC->>PERS: GameLobbyRepository.findById(id)
        PERS-->>SVC: GameLobbyEntity
        SVC->>SVC: lobby.addUser(user)
        SVC->>PERS: GameLobbyRepository.flush()
        SVC-->>RES: GameLobbyEntity
        RES-->>CC: 200 GameLobby
        CC-->>UI: joined

        note over UI,RES: Start game (owner only)
        UI->>CC: startGame()
        CC->>RES: POST /lobbies/current/start
        RES->>SVC: AuthService.getUser(SecurityContext)
        RES->>SVC: GameLobbyService.startGame(owner)
        SVC->>CORE: new Game(userIds, true)
        SVC->>PERS: lobby.flush()
        RES-->>CC: 200

        note over UI,RES: Get current user game state
        UI->>CC: getUserGameState()
        CC->>RES: GET /lobbies/current/game
        RES->>SVC: AuthService.getUser(SecurityContext)
        RES->>SVC: GameLobbyService.getUserGameState(user)
        SVC->>CORE: lobby.getGame().getUserGameState(user.id)
        CORE-->>SVC: UserGameState
        RES-->>CC: 200 UserGameState
        CC-->>UI: update UI

        note over UI,RES: Play move
        UI->>CC: playMove(moveType, cards?, cardIndex?)
        CC->>RES: POST /lobbies/current/game (MoveRequest)
        RES->>SVC: AuthService.getUser(SecurityContext)
        RES->>SVC: GameLobbyService.playMove(user, move)
        SVC->>CORE: switch(moveType){ playCardFromHand | playCardFromFaceUp | playCardFromFaceDown | drawPlayPile }
        CORE-->>SVC: game state updated
        SVC->>PERS: lobby.flush() (state -> FINISHED if game.isGameFinished())
        RES->>SVC: GameLobbyService.getUserGameState(user)
        SVC->>CORE: game.getUserGameState(user.id)
        CORE-->>SVC: UserGameState
        RES-->>CC: 200 UserGameState
        CC-->>UI: update UI

    note over RES,UI: Errors are returned as 400 with ProblemResponse for invalid inputs or illegal game states
```
This sequence diagram illustrates the full user journey through our application Kortkompis and how the different architectural components work together.

# Playing with friends (us-1)

As a student who wants to stay connected with friends, I want an application to play our favorite card game 
"Shithead" ("Idiot") online. 

## UI features needed: 
- Online
    - Visible usernames
    - Visual indicator to show who's turn it is
    - Visual turn timer and warning when time gets low
    - Icons or avatars for each player
- General
    - Interactive cards
        - Interactivity with cards in your hand and on the table
        - Animations when the playing cards move
        - Animations when playing cards from hand and drawing cards from draw pile
    - Winning/losing animations after the game is finished
    - Nice background or other visual decorations

## Technical features needed: 
- Online
    - Creating game lobbies and joining existing lobbies
    - Starting game with lobby
    - Exiting game
    - Turn timer, which limits the thinking time of each player
- General
    - Card logic
        - Draw cards from draw pile
        - Play cards to the table
        - Swap cards with those on the table, at the start of the game 
    - Detection of game win/loss
    - Creation and customization of user profiles

________________________________________________________________________________________________________________________________________________________________________

# Competetive gameplay (us-2)

As a person who loves cardgames, shithead especially, I want a platform to play the game more often and competitively. I want to compete
against other players so that I can see my progression and improve my skills. 

## UI features needed:
- Scoreboard/ranking accessibility from the main menu
- Visualization of personal stats and history

## Technical features needed:
- Scoreboard tracking wins and losses
- Ranking system
- Need database to persist user profiles, stats and rankings/scoreboard
- Dynamic updates of ranking system after games

# Playing Kortkompis

In *Idiot*, players take turns playing cards onto a shared pile. Each player can see their own hand. When a player cannot make a legal move, they pick up the pile. The goal is to get rid of all your cards.

![Early interface sketch showing four players around the card table](../docs/assets/screenshot.png)

*Early interface sketch showing a player's hand, the draw pile and the shared pile.*

## From lobby to game

1. Register or sign in, then create a lobby or join an existing one.
2. The lobby owner starts the game.
3. The client sends each move to the server, which checks the rules and supplies the updated player view.

See the [sequence diagram](../docs/release3/sequence-diagram.md) for the request flow and the [main README](../README.md) for build instructions. The original [user stories](../docs/user-stories.md) also describe planned features.

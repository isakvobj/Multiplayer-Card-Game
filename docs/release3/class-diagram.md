## Class diagram

```mermaid

classDiagram

    class Game {
                -static final int NUM_PLAYER_CARDS
                -static final int NUM_EQUAL
                -List~PlayingCard~ drawPile
                -List~PlayingCard~ playPile
                -int numPlayers
                -List~List~PlayingCard~~playerHands
                -List~List~PlayingCard~~playerFaceDownCards
                -List~List~PlayingCard~~playerFaceUpCards
                -int currentTurn

                +Game()
                +Game(List~Long~, boolean, List~PlayingCard~)
                +Game(List~Long~, boolean)
                +Game(int, List~PlayingCard~)
                +void playCardFromHand(long, List~PlayingCard~)
                +void playCardFromFaceUp(long, List~PlayingCard~)
                +void playCardFromFaceDown(long, int)
                +void drawPlayPile(long)
                +UserGameState getUserGameState(long)
                +boolean isGameFinished()

                -void dealCards()
                -void playCards(long, List~PlayingCard~, List~PlayingCard~, boolean)
                -void updateTurn()
                -boolean lastEqual()
                -boolean playerFinished(int)
                -void fillHand(int)
                +List~PlayingCard~ createShuffledDeck()

    }

    class UserGameState {
            +int currentTurn
            +List~Long~ turnOrder
            +int drawPileSize
            +int playPileSize
            +PlayingCard playPileTop
            +List~Integer~ tableFaceDown
            +List~List~PlayingCard~~ tableFaceUp
            +List~Integer~ handSizes
            +List~PlayingCard~ cardHand

            +UserGameState(int, List~Long~, int, int, PlayingCard, List~Integer~, List~List~PlayingCard~~, List~Integer~, List~PlayingCard~)
            +List~Long~ turnOrder()
            +List~Integer~ tableFaceDown()
            +List~List~PlayingCard~~ tableFaceUp()
            +List~Integer~ handSizes()
            +List~PlayingCard~ cardHand()
        }

    class PlayingCard {
            -final Rank rank
            -final Suit suit

            +PlayingCard(Rank, Suit)
            +Rank getRank()
            +Suit getSuit()
            +boolean isTen()
            +boolean isTwo()
            +int comparePriority(PlayingCard)
            +boolean equals(Object)
            +int hashCode()
        }

    class Rank {
            <<enumeration>>
            TWO(2)
            THREE(3)
            FOUR(4)
            FIVE(5)
            SIX(6)
            SEVEN(7)
            EIGHT(8)
            NINE(9)
            TEN(10)
            JACK(11)
            QUEEN(12)
            KING(13)
            ACE(14)

            +int getValue()
            +Rank fromValue()
            +int NUMRANK
        }

    class Suit {
            <<enumeration>>
            HEARTS
            CLUBS
            SPADES
            DIAMONDS
        }

        %% === Relations ===
    Game "1" --> "*" PlayingCard : uses
    Game --> UserGameState : returns
    UserGameState "1" --> "*" PlayingCard : contains
    PlayingCard "1" --> "1" Rank : has  
    PlayingCard "1" --> "1" Suit : has
```
This class diagram shows the class Game that handles the logic during a game of shithead. Game uses the class PlayingCards and returns a UserGamestate for the user. 

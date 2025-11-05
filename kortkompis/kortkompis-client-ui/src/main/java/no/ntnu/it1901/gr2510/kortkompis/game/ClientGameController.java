package no.ntnu.it1901.gr2510.kortkompis.game;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;
import no.ntnu.it1901.gr2510.kortkompis.FontLoader;
import no.ntnu.it1901.gr2510.kortkompis.cards.CardImageLoader;
import no.ntnu.it1901.gr2510.kortkompis.models.card.PlayingCard;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Rank;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Suit;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.UserGameState;

/**
 * Controller class for managing the client-side game interface and logic.
 * This class handles the display and interaction of cards in a card game,
 * including player areas, draw and play piles, and card selections.
 */
public final class ClientGameController {
    /** The logged in user. */
    private UserData user;

    /** The ID of the game. */
    private String gameID;

    /** Rotation value for left-oriented player areas. */
    private static final int ROTATION_TO_LEFT = 90;

    /** Rotation value for top-oriented player areas. */
    private static final int ROTATION_TO_TOP = 180;

    /** Rotation value for right-oriented player areas. */
    private static final int ROTATION_TO_RIGHT = -90;

    /** Spacing between cards and piles. */
    private static final int SPACING = 10;

    /** Minimum overlap between stacked cards. */
    private static final int MIN_OVERLAP = 10;

    /** Number of card piles per player area. */
    private static final int NUM_PILES = 3;

    /** Variation factor in random generation of piles. */
    private static final int VARIATION = 4;

    /** Seed for random generation. */
    private static final int SEED = 30;

    /** Random generator for controller. */
    private static final Random RANDOM = new Random(SEED);

    /** Index of fourth player (right). */
    private static final int PLAYER_FOUR_INDEX = 3;

    /** Offset to visually raise selected cards. */
    private static final int SELECTED_OFFSET = -4;

    /** Color of the glow effect for selected cards. */
    private static final Color SELECTED_GLOW_COLOR = Color.GRAY;

    /** Width of the glow effect. */
    private static final int SELECTED_GLOW_WIDTH = 20;

    /** Height of the glow effect. */
    private static final int SELECTED_GLOW_HEIGHT = 20;

    /** Spread factor for the glow effect. */
    private static final double SELECTED_GLOW_SPREAD = 0.6;

    /** Transition duration in seconds for selection effect. */
    private static final double SELECTED_TRANSITION_DURATION = 0.1;

    /** The {@link Timeline} that sets highlighting of player labels. */
    private Timeline highlightTimeline;

    /** Transition duration in seconds for turn highlighting. */
    private static final double HIGHLIGHT_TRANSITION_DURATION = 0.6;

    /** Font size for player labels. */
    private static final int FONT_SIZE = 30;

    /** Table pane for player 1 (bottom). */
    @FXML private Pane tablePane1;

    /** Hand pane for player 1 (bottom). */
    @FXML private Pane handPane1;

    /** Label for player 1 (bottom). */
    @FXML private Label player1Label;

    /** Pane for player 1 label (bottom). */
    @FXML private Pane idPane1;

    /** Hand pane for player 2 (left). */
    @FXML private Pane handPane2;

    /** Table pane for player 2 (left). */
    @FXML private Pane tablePane2;

    /** Label for player 2 (left). */
    @FXML private Label player2Label;

    /** Pane for player 2 label (left). */
    @FXML private Pane idPane2;

    /** Hand pane for player 3 (top). */
    @FXML private Pane handPane3;

    /** Table pane for player 3 (top). */
    @FXML private Pane tablePane3;

    /** Label for player 3 (top). */
    @FXML private Label player3Label;

    /** Pane for player 3 label (top). */
    @FXML private Pane idPane3;

    /** Table pane for player 4 (right). */
    @FXML private Pane tablePane4;

    /** Hand pane for player 4 (right). */
    @FXML private Pane handPane4;

    /** Label for player 4 (right). */
    @FXML private Label player4Label;

    /** Pane for player 4 label (right). */
    @FXML private Pane idPane4;

    /** Pane representing the draw pile. */
    @FXML private Pane drawPilePane;

    /** Pane representing the play pile. */
    @FXML private Pane playPilePane;

    /** The card image loader of the controller. */
    private final CardImageLoader cardImageLoader = new CardImageLoader();

    /** Indices of selected cards in the player's hand. */
    private final Set<Integer> selectedHandIndices = new HashSet<>();

    /** Indices of selected face-up cards. */
    private final Set<Integer> selectedFaceUpIndices = new HashSet<>();

    /** Index of the selected face-down card, if any. */
    private Integer selectedFaceDownIndex = null;

    /**
     * Initializes the game interface and sets up example state data.
     * This method is automatically called by JavaFX upon loading the FXML.
     */
    @FXML
    public void initialize() {
        final int exampleDrawpileSize = 40;
        final int examplePlaypileSize = 12;
        final int exampleFaceDownNums = 3;
        final int exampleHandSize = 3;

        UserGameState state = new UserGameState(
            0,
            List.of(0L, 0L, 0L, 0L),
            exampleDrawpileSize,
            examplePlaypileSize,
            new PlayingCard(Rank.JACK, Suit.DIAMONDS),
            List.of(exampleFaceDownNums, exampleFaceDownNums,
                exampleFaceDownNums, exampleFaceDownNums),
            List.of(
                List.of(
                    new PlayingCard(Rank.ACE, Suit.HEARTS),
                    new PlayingCard(Rank.THREE, Suit.SPADES),
                    new PlayingCard(Rank.TWO, Suit.DIAMONDS)),
                List.of(
                    new PlayingCard(Rank.EIGHT, Suit.SPADES),
                    new PlayingCard(Rank.EIGHT, Suit.CLUBS),
                    new PlayingCard(Rank.SIX, Suit.DIAMONDS)),
                List.of(
                    new PlayingCard(Rank.KING, Suit.HEARTS),
                    new PlayingCard(Rank.NINE, Suit.HEARTS),
                    new PlayingCard(Rank.QUEEN, Suit.SPADES)),
                List.of(
                    new PlayingCard(Rank.ACE, Suit.DIAMONDS),
                    new PlayingCard(Rank.THREE, Suit.CLUBS),
                    new PlayingCard(Rank.SEVEN, Suit.CLUBS))
            ),
            List.of(exampleHandSize, exampleHandSize,
                exampleHandSize, exampleHandSize),
            List.of(
                new PlayingCard(Rank.TEN, Suit.DIAMONDS),
                new PlayingCard(Rank.NINE, Suit.HEARTS),
                new PlayingCard(Rank.EIGHT, Suit.CLUBS)
        ));

        updateUI(state);

        addPlayerID("Isak", "Jonas", "Ashish", "Pisit");
    }


    /**
     * Updates the UI according to given UserGameState.
     * @param state the UserGameState that is meant for the client
     */
    public void updateUI(final UserGameState state) {
        setupDrawPile(drawPilePane, state.drawPileSize());
        updatePlayPile(playPilePane, state.playPileSize(),
            state.playPileTop(), state.currentTurn() == 0);
        setupPileListeners(drawPilePane, state.drawPileSize(),
            playPilePane, state.playPileSize(),
            state.playPileTop(), state.currentTurn() == 0);

        List<Integer> rotations = List.of(
            0, ROTATION_TO_LEFT, ROTATION_TO_TOP, ROTATION_TO_RIGHT);
        List<Pane> tablePanes = List.of(
            tablePane1, tablePane2, tablePane3, tablePane4);
        List<Pane> handPanes = List.of(
            handPane1, handPane2, handPane3, handPane4);

        List<List<PlayingCard>> hands = IntStream
            .range(0, state.handSizes().size())
            .mapToObj(playerIndex ->
                playerIndex == 0
                ? state.cardHand()
                : IntStream.range(0, state.handSizes().get(playerIndex))
                    .mapToObj(cardIndex -> (PlayingCard) null)
                    .collect(Collectors.toList())
            )
            .collect(Collectors.toList());

        for (int i = 0; i < state.handSizes().size(); i++) {
            setupPlayerArea(tablePanes.get(i), handPanes.get(i),
                state.tableFaceUp().get(i),
                state.tableFaceDown().get(i),
                hands.get(i),
                rotations.get(i));
        }
        highlightTurn(state.currentTurn());
    }

    /**
     * Sets up resize listeners for the
     * table and hand panes of a player area.
     *
     * @param tablePane the pane for table cards
     * @param handPane the pane for hand cards
     * @param faceUpCards the list of face-up cards
     * @param numFaceDownCards the number of face-down cards
     * @param handCards the list of hand cards
     * @param rotation the rotation of the player area
     */
    private void addResizeListeners(final Pane tablePane,
                                    final Pane handPane,
                                    final List<PlayingCard> faceUpCards,
                                    final int numFaceDownCards,
                                    final List<PlayingCard> handCards,
                                    final int rotation) {
        if (tablePane != null) {
            tablePane.layoutBoundsProperty().addListener(
                (obs, oldBounds, newBounds) ->
                    setupFaceUpAndDownCards(tablePane, faceUpCards,
                        numFaceDownCards, handCards, rotation)
            );
        }
        if (handPane != null) {
            handPane.layoutBoundsProperty().addListener(
                (obs, oldBounds, newBounds) ->
                    setupHandCards(handPane, handCards,
                        rotation)
            );
        }
    }

    /**
     * Initializes the fields of the game controller.
     *
     * @param user the {@link UserData} of the logged in user
     * @param gameID the {@link String} containing the gameID of the game
     */
    public void setFields(final UserData user, final String gameID) {
        this.user = user;
        if (gameID == null) {
            this.gameID = "123";
        } else {
            this.gameID = gameID;
        }
    }

    /**
     * Sets up the player area including table and hand panes.
     *
     * @param tablePane the pane for table cards
     * @param handPane the pane for hand cards
     * @param faceUpCards the list of face-up cards
     * @param numFaceDownCards the number of face-down cards
     * @param handCards the list of hand cards
     * @param rotation the rotation of the player area
     */
    private void setupPlayerArea(final Pane tablePane, final Pane handPane,
                                 final List<PlayingCard> faceUpCards,
                                 final int numFaceDownCards,
                                 final List<PlayingCard> handCards,
                                 final int rotation) {
        if (tablePane == null || handPane == null) {
            return;
        }

        setupFaceUpAndDownCards(tablePane,
            faceUpCards, numFaceDownCards, handCards, rotation);
        setupHandCards(handPane, handCards, rotation);
        addResizeListeners(
            tablePane, handPane,
            faceUpCards, numFaceDownCards, handCards,
            rotation);
    }

    /**
     * Sets up the face-up and face-down cards in the table pane.
     *
     * @param pane the pane to set up cards in
     * @param faceUpCards the list of face-up cards
     * @param numFaceDownCards the number of face-down cards
     * @param hand the hand of the player with the face-up and down cards.
     * @param rotation the rotation of the pane
     */
    private void setupFaceUpAndDownCards(final Pane pane,
                                        final List<PlayingCard> faceUpCards,
                                        final int numFaceDownCards,
                                        final List<PlayingCard> hand,
                                        final int rotation) {
        pane.getChildren().clear();

        double crossOffset = SPACING * getCrossOffsetSign(rotation);
        double stackOffset = SPACING * getStackOffsetSign(rotation);

        boolean vertical = Math.abs(rotation) == ROTATION_TO_LEFT;
        boolean isClient = rotation == 0;

        double cardW = vertical
            ? CardImageLoader.CARD_HEIGHT
            : CardImageLoader.CARD_WIDTH;
        double cardH = vertical
            ? CardImageLoader.CARD_WIDTH
            : CardImageLoader.CARD_HEIGHT;

        double effectiveStackDirectionSize = vertical ? cardH : cardW;
        double effectiveCrossSize = vertical ? cardW : cardH;

        double crossMin = Math.min(0, crossOffset);
        double crossMax = Math.max(0, crossOffset);
        double crossSpan = crossMax - crossMin;

        double stackMin = Math.min(0, stackOffset);
        double stackMax = Math.max(0, stackOffset);
        double stackSpan = stackMax - stackMin;

        double stackLength =
            (NUM_PILES - 1) * (effectiveStackDirectionSize + SPACING)
                + effectiveStackDirectionSize + stackSpan;

        double totalWidth = vertical
            ? effectiveCrossSize + crossSpan
            : stackLength;
        double totalHeight = vertical
            ? stackLength
            : effectiveCrossSize + crossSpan;

        double startXAdjust = vertical ? crossMin : stackMin;
        double startYAdjust = vertical ? stackMin : crossMin;

        pane.setMinWidth(totalWidth);
        pane.setMinHeight(totalHeight);
        pane.setPrefWidth(totalWidth);
        pane.setPrefHeight(totalHeight);

        double startX = (pane.getWidth() - totalWidth) / 2 - startXAdjust;
        double startY = (pane.getHeight() - totalHeight) / 2 - startYAdjust;

        boolean offsetInY = !vertical;

        for (int i = 0; i < numFaceDownCards; i++) {
            final int index = i;
            double posX = vertical
                ? startX
                : startX + i * (effectiveStackDirectionSize + SPACING);
            double posY = vertical
                ? startY + i * (effectiveStackDirectionSize + SPACING)
                : startY;

            ImageView back = createCardView(null, rotation);
            double backPosX = posX + (offsetInY ? 0 : crossOffset);
            double backPosY = posY + (offsetInY ? crossOffset : 0);
            back.setLayoutX(backPosX);
            back.setLayoutY(backPosY);

            if (selectedFaceDownIndex != null
                && selectedFaceDownIndex == i && isClient) {
                back.setTranslateY(SELECTED_OFFSET);
                applySelectionEffect(back);
            }

            if (isClient) {
                back.setOnMouseClicked(
                    e -> handleFaceDownCardClick(index, hand,
                        faceUpCards, numFaceDownCards));
                back.setStyle("-fx-cursor: hand;");
            }

            pane.getChildren().add(back);
        }

        for (int i = 0; i < faceUpCards.size(); i++) {
            final int index = i;
            PlayingCard card = faceUpCards.get(i);
            if (card == null) {
                continue;
            }
            double posX = vertical
                ? startX
                : startX + i * (effectiveStackDirectionSize + SPACING);
            double posY = vertical
                ? startY + i * (effectiveStackDirectionSize + SPACING)
                : startY;
            ImageView cardView = createCardView(
                card, rotation);
            double facePosX = posX + (offsetInY ? stackOffset : 0);
            double facePosY = posY + (offsetInY ? 0 : stackOffset);
            cardView.setLayoutX(facePosX);
            cardView.setLayoutY(facePosY);

            if (selectedFaceUpIndices.contains(i) && isClient) {
                cardView.setTranslateY(SELECTED_OFFSET);
                applySelectionEffect(cardView);
            }

            if (isClient) {
                cardView.setOnMouseClicked(
                    e -> handleFaceUpCardClick(index, cardView, hand));
                cardView.setStyle("-fx-cursor: hand;");
            }

            pane.getChildren().add(cardView);
        }
    }

    /**
     * Gets the sign for cross offset based on rotation.
     *
     * @param rotation the rotation value
     * @return the sign for cross offset
     */
    private double getCrossOffsetSign(final int rotation) {
        if (rotation == 0) {
            return -1;
        }
        if (rotation == ROTATION_TO_LEFT) {
            return 1;
        }
        if (rotation == ROTATION_TO_TOP) {
            return 1;
        }
        if (rotation == ROTATION_TO_RIGHT) {
            return -1;
        }
        return -1;
    }

    /**
     * Gets the sign for stack offset based on rotation.
     *
     * @param rotation the rotation value
     * @return the sign for stack offset
     */
    private double getStackOffsetSign(final int rotation) {
        if (rotation == 0) {
            return 1;
        }
        if (rotation == ROTATION_TO_LEFT) {
            return 1;
        }
        if (rotation == ROTATION_TO_TOP) {
            return -1;
        }
        if (rotation == ROTATION_TO_RIGHT) {
            return -1;
        }
        return 1;
    }

    /**
     * Sets up the hand cards in the hand pane.
     *
     * @param pane the pane to set up hand cards in
     * @param hand the list of hand cards
     * @param rotation the rotation of the pane
     */
    private void setupHandCards(final Pane pane,
                                final List<PlayingCard> hand,
                                final int rotation) {
        pane.getChildren().clear();

        boolean vertical = Math.abs(rotation) == ROTATION_TO_LEFT;
        boolean isClient = rotation == 0;

        double cardW = vertical
            ? CardImageLoader.CARD_HEIGHT
            : CardImageLoader.CARD_WIDTH;
        double cardH = vertical
            ? CardImageLoader.CARD_WIDTH
            : CardImageLoader.CARD_HEIGHT;

        double effectiveStackDirectionSize = vertical ? cardH : cardW;
        double effectiveCrossSize = vertical ? cardW : cardH;

        double fixedStackLength =
            NUM_PILES * effectiveStackDirectionSize + 2 * SPACING;

        int numCards = hand.size();
        double overlap;
        double groupSize;

        if (numCards == 1) {
            overlap = 0;
            groupSize = effectiveStackDirectionSize;
        } else {
            overlap = (fixedStackLength - effectiveStackDirectionSize)
                / (numCards - 1);
            if (overlap < MIN_OVERLAP) {
                overlap = MIN_OVERLAP;
            }
            groupSize = (numCards - 1) * overlap + effectiveStackDirectionSize;
        }

        double totalWidth = vertical ? effectiveCrossSize : groupSize;
        double totalHeight = vertical ? groupSize : effectiveCrossSize;

        double minGroupSize =
            (NUM_PILES - 1) * MIN_OVERLAP + effectiveStackDirectionSize;

        double minTotalWidth = vertical ? effectiveCrossSize : minGroupSize;
        double minTotalHeight = vertical ? minGroupSize : effectiveCrossSize;

        pane.setMinWidth(Math.max(minTotalWidth, totalWidth));
        pane.setMinHeight(Math.max(minTotalHeight, totalHeight));

        double startX = (pane.getWidth() - totalWidth) / 2;
        double startY = (pane.getHeight() - totalHeight) / 2;

        for (int i = 0; i < numCards; i++) {
            final int index = i;
            ImageView cardView = createCardView(hand.get(i), rotation);
            double posX = vertical ? startX : startX + i * overlap;
            double posY = vertical ? startY + i * overlap : startY;
            cardView.setLayoutX(posX);
            cardView.setLayoutY(posY);

            if (selectedHandIndices.contains(i) && isClient) {
                cardView.setTranslateY(SELECTED_OFFSET);
                applySelectionEffect(cardView);
            }

            if (hand.get(i) != null && isClient) {
                cardView.setOnMouseClicked(
                    e -> handleHandCardClick(index, cardView));
                cardView.setStyle("-fx-cursor: hand;");
            }
            pane.getChildren().add(cardView);
        }
    }

    /**
     * Handles the click event on a hand card.
     *
     * @param index the index of the clicked card
     * @param cardView the {@link ImageView} of the clicked card
     */
    private void handleHandCardClick(final int index,
                                     final ImageView cardView) {
        if (selectedHandIndices.contains(index)) {
            selectedHandIndices.remove(index);
            cardView.setTranslateY(0);
            removeSelectionEffect(cardView);
        } else {
            selectedHandIndices.add(index);
            cardView.setTranslateY(SELECTED_OFFSET);
            applySelectionEffect(cardView);
        }
        System.out.println("Selected hand cards: " + selectedHandIndices);
    }

    /**
     * Handles the click event on a face-up card.
     *
     * @param index the index of the clicked card
     * @param cardView the {@link ImageView} of the clicked card
     * @param hand the hand of the player with the face up card
     */
    private void handleFaceUpCardClick(final int index,
                                       final ImageView cardView,
                                       final List<PlayingCard> hand) {
        if (!hand.isEmpty()) {
            System.out.println(
                "Cannot select face-up cards while hand has cards");
            return;
        }

        if (selectedFaceUpIndices.contains(index)) {
            selectedFaceUpIndices.remove(index);
            cardView.setTranslateY(0);
            removeSelectionEffect(cardView);
        } else {
            selectedFaceUpIndices.add(index);
            cardView.setTranslateY(SELECTED_OFFSET);
            applySelectionEffect(cardView);
        }

        System.out.println("Selected face-up cards: " + selectedFaceUpIndices);
    }

    /**
     * Handles the click of a face down card.
     * @param index the index of the face down card
     * @param hand the hand of the player with the face down card
     * @param faceUpCards the face up cards of the player
     * with the face down card
     * @param numFaceDownCards the number of face down cards for
     * the player with the face down card
     */
    private void handleFaceDownCardClick(final int index,
                                         final List<PlayingCard> hand,
                                         final List<PlayingCard> faceUpCards,
                                         final int numFaceDownCards) {
        if (!hand.isEmpty() || faceUpCards.size() > 0) {
            System.out.println("Cannot select face-down cards "
                + "while hand or face-up cards exist");
            return;
        }

        if (selectedFaceDownIndex != null && selectedFaceDownIndex == index) {
            selectedFaceDownIndex = null;
        } else {
            selectedFaceDownIndex = index;
        }

        setupFaceUpAndDownCards(tablePane1, faceUpCards,
            numFaceDownCards, hand, 0);

        System.out.println("Selected face-down card: " + selectedFaceDownIndex);
    }

    /**
     * Handles the click event on the play pile.
     */
    private void handlePlayPileClick() {
        if (!selectedHandIndices.isEmpty()) {
            System.out.println(user.getUsername() + " played hand card(s): "
                + selectedHandIndices + " in game: " + gameID);
        } else if (!selectedFaceUpIndices.isEmpty()) {
            System.out.println(user.getUsername() + " played face up card(s): "
                + selectedFaceUpIndices + " in game: " + gameID);
        } else if (selectedFaceDownIndex != null) {
            System.out.println(user.getUsername() + " played face down card: "
                + selectedFaceDownIndex + " in game: " + gameID);
        } else {
            System.out.println(user.getUsername()
                + " drawed entire play pile in game: " + gameID);
        }

    }

    /**
     * Applies a selection effect to the given card view.
     *
     * @param cardView the {@link ImageView} to apply the effect to
     */
    private void applySelectionEffect(final ImageView cardView) {
        DropShadow glow = new DropShadow();
        glow.setColor(SELECTED_GLOW_COLOR);
        glow.setWidth(SELECTED_GLOW_WIDTH);
        glow.setHeight(SELECTED_GLOW_HEIGHT);
        glow.setSpread(0);

        cardView.setEffect(glow);

        Timeline fadeIn = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(glow.spreadProperty(), 0)),
            new KeyFrame(Duration.seconds(SELECTED_TRANSITION_DURATION),
                new KeyValue(glow.spreadProperty(), SELECTED_GLOW_SPREAD))
        );
        fadeIn.play();
    }

    /**
     * Removes the selection effect from the given card view.
     *
     * @param cardView the {@link ImageView} to remove the effect from
     */
    private void removeSelectionEffect(final ImageView cardView) {
        if (cardView.getEffect() instanceof DropShadow glow) {
            Timeline fadeOut = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(glow.spreadProperty(), glow.getSpread())),
                new KeyFrame(Duration.seconds(SELECTED_TRANSITION_DURATION),
                    new KeyValue(glow.spreadProperty(), 0))
            );
            fadeOut.setOnFinished(e -> cardView.setEffect(null));
            fadeOut.play();
        }
    }


    /**
     * Creates an {@link ImageView} for a card with the given rotation.
     *
     * @param card the {@link PlayingCard} to display, or null for back
     * @param rotation the rotation in degrees
     * @return the created {@link ImageView}
     */
    private ImageView createCardView(final PlayingCard card,
                                    final int rotation) {
        Image originalImage;
        if (card == null) {
            originalImage = cardImageLoader.getCardBack().getImage();
        } else {
            originalImage = cardImageLoader.getCardImage(card).getImage();
        }

        ImageView temp = new ImageView(originalImage);
        temp.setFitWidth(CardImageLoader.CARD_WIDTH);
        temp.setFitHeight(CardImageLoader.CARD_HEIGHT);
        temp.setRotate(rotation);

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = temp.snapshot(params, null);

        return new ImageView(rotatedImage);
    }

    /**
     * Sets up a general pile with a given size and of a specific card.
     * @param pane the pane to generate the pile in
     * @param pileSize the size of the pile
     * @param card the card to fill the pile with
     */
    private void setupPile(final Pane pane, final int pileSize,
                            final PlayingCard card) {
        pane.getChildren().clear();

        if (pileSize == 0) {
            return;
        }

        double centerX = (pane.getWidth()
            - CardImageLoader.CARD_WIDTH) / 2;
        double centerY = (pane.getHeight()
            - CardImageLoader.CARD_HEIGHT) / 2;

        for (int i = 0; i < pileSize; i++) {
            ImageView cardView = createCardView(card, 0);

            double randomX = (RANDOM.nextDouble() * 2 - 1) * VARIATION;
            double randomY = (RANDOM.nextDouble() * 2 - 1) * VARIATION;

            cardView.setLayoutX(centerX + randomX);
            cardView.setLayoutY(centerY + randomY);

            pane.getChildren().add(cardView);
        }
    }

    /**
     * Sets up the draw pile with the given size.
     * @param pane the pane for the draw pile
     * @param drawPileSize the number of cards in the draw pile
     */
    private void setupDrawPile(final Pane pane, final int drawPileSize) {
        setupPile(pane, drawPileSize, null);
    }

    /**
     * Updates the play pile with the given size and top card.
     * @param pane the pane for the play pile
     * @param playPileSize the number of cards in the play pile
     * @param playPileTop the top {@link PlayingCard} of the play pile
     * @param isCurrentPlayer whether the current player can interact with it
     */
    private void updatePlayPile(final Pane pane, final int playPileSize,
                                final PlayingCard playPileTop,
                                final boolean isCurrentPlayer) {

        if (playPileTop == null) {
            pane.getChildren().clear();
            pane.setOnMouseClicked(
                e -> handlePlayPileClick());
            pane.setCursor(Cursor.HAND);
            return;
        }

        setupPile(pane, playPileSize - 1,
            new PlayingCard(Rank.ACE, Suit.SPADES));

        double centerX = (pane.getWidth()
            - CardImageLoader.CARD_WIDTH) / 2;
        double centerY = (pane.getHeight()
            - CardImageLoader.CARD_HEIGHT) / 2;

        ImageView cardView = createCardView(playPileTop, 0);

        cardView.setLayoutX(centerX);
        cardView.setLayoutY(centerY);

        if (isCurrentPlayer) {
            cardView.setOnMouseEntered(e -> applySelectionEffect(cardView));
            cardView.setOnMouseExited(e -> removeSelectionEffect(cardView));
            cardView.setOnMouseClicked(
                e -> handlePlayPileClick());
            cardView.setStyle("-fx-cursor: hand;");
        }

        pane.getChildren().add(cardView);
    }

    /**
     * Sets up listeners that update the alignment of the piles
     * when the window is resized.
     * @param drawPane the pane for the draw pile
     * @param drawPileSize the size of the draw pile
     * @param playPane the pane for the play pile
     * @param playPileSize the size of the play pile
     * @param playTop the top {@link PlayingCard} of the play pile
     * @param isCurrentPlayer whether the player assosiated with the
     * controller has their turn now
     */
    private void setupPileListeners(final Pane drawPane, final int drawPileSize,
                                    final Pane playPane, final int playPileSize,
                                    final PlayingCard playTop,
                                    final boolean isCurrentPlayer) {
        drawPane.layoutBoundsProperty().addListener(
            (obs, oldBounds, newBounds) ->
                setupDrawPile(drawPane, drawPileSize)
        );

        playPane.layoutBoundsProperty().addListener(
            (obs, oldBounds, newBounds) ->
                updatePlayPile(playPane, playPileSize,
            playTop, isCurrentPlayer)
        );
    }

    /**
     * Adds player ids to labels for all players.
     * @param player1ID the player ID of player 1 (bottom)
     * @param player2ID the player ID of player 2 (left)
     * @param player3ID the player ID of player 3 (top)
     * @param player4ID the player ID of player 4 (right)
     */
    private void addPlayerID(final String player1ID, final String player2ID,
                            final String player3ID, final String player4ID) {
        List<Label> playerLabels = List.of(
            player1Label, player2Label, player3Label, player4Label);
        List<String> playerIDs = Arrays.asList(
            player1ID, player2ID, player3ID, player4ID);
        List<Pane> idPanes = List.of(
            idPane1, idPane2, idPane3, idPane4
        );

        Font font = FontLoader.getStarCrush(FONT_SIZE);

        for (int i = 0; i < playerIDs.size(); i++) {
            final int playerIndex = i;
            playerLabels.get(playerIndex).setText(playerIDs.get(playerIndex));
            playerLabels.get(playerIndex).setFont(font);
            idPanes.get(playerIndex).layoutBoundsProperty().addListener(
                (obs, oldBounds, newBounds) ->
                    centerLabel(playerLabels.get(playerIndex),
                    idPanes.get(playerIndex), playerIndex)
            );
            Platform.runLater(() -> {
                centerLabel(
                    playerLabels.get(playerIndex),
                    idPanes.get(playerIndex), playerIndex);
            });
        }
    }

    /**
     * Centers the label (playerID)
     * of a given pane based on player index.
     * @param label the label to be centered
     * @param pane the pane containing the label
     * @param playerIndex the player index of the
     * player assosiated with the label
     */
    private void centerLabel(final Label label,
                            final Pane pane, final int playerIndex) {
        label.applyCss();
        label.layout();
        double w = label.prefWidth(-1);
        double h = label.prefHeight(-1);

        if (playerIndex == 0 || playerIndex == 2) {
            label.setLayoutX((pane.getWidth() - w) / 2);
        }
        if (playerIndex == PLAYER_FOUR_INDEX) {
            label.setLayoutX(
                pane.getWidth() - w);
        }
        label.setLayoutY((pane.getHeight() - h) / 2);
    }

    /**
     * Highlights the label for the player
     * with the current turn.
     * @param currentTurn the index of the player with
     * the current turn
     */
    private void highlightTurn(final int currentTurn) {
        List<Label> playerLabels = List.of(
            player1Label, player2Label,
            player3Label, player4Label
        );

        for (Label label : playerLabels) {
            label.setStyle("-fx-background-color: transparent;");
        }

        if (highlightTimeline != null) {
            highlightTimeline.stop();
        }

        Label currentLabel = playerLabels.get(currentTurn);

        String blinkOn = "-fx-background-color: rgba(255, 80, 80, 0.9);"
            + "-fx-border-color: black;"
            + "-fx-border-width: 2;"
            + "-fx-border-style: solid;"
            + "-fx-border-radius: 4;"
            + "-fx-background-radius: 4;"
            + "-fx-text-fill: white;";

        String blinkOff = "-fx-background-color: rgba(255, 150, 150, 0.2);"
            + "-fx-border-color: rgba(0,0,0,0.4);"
            + "-fx-border-width: 2;"
            + "-fx-border-style: dashed;"
            + "-fx-border-radius: 4;"
            + "-fx-background-radius: 4;"
            + "-fx-text-fill: black;";

        highlightTimeline = new Timeline(
            new KeyFrame(Duration.ZERO,
                e -> currentLabel.setStyle(blinkOff)),
            new KeyFrame(Duration.seconds(HIGHLIGHT_TRANSITION_DURATION),
                e -> currentLabel.setStyle(blinkOn))
        );

        highlightTimeline.setCycleCount(Animation.INDEFINITE);
        highlightTimeline.setAutoReverse(true);
        highlightTimeline.play();
    }
}

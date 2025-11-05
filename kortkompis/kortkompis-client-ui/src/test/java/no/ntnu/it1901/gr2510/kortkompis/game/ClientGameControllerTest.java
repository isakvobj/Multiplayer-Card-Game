package no.ntnu.it1901.gr2510.kortkompis.game;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.models.card.PlayingCard;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Rank;
import no.ntnu.it1901.gr2510.kortkompis.models.card.Suit;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;
import no.ntnu.it1901.gr2510.kortkompis.models.lobby.UserGameState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.matcher.base.NodeMatchers;
import org.testfx.matcher.control.LabeledMatchers;
import org.testfx.util.WaitForAsyncUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.testfx.api.FxAssert.verifyThat;

@ExtendWith(ApplicationExtension.class)
public final class ClientGameControllerTest extends ApplicationTest {

    static {
        System.setProperty("testfx.robot", "glass");
        System.setProperty("testfx.headless", "true");
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.text", "t2k");
        System.setProperty("java.awt.headless", "true");
    }

    /** The client game controller to be tested. */
    private ClientGameController controller;

    /** The stage of the testing scene. */
    private Stage stage;

    /** The size of the drawpile generated in testing. */
    private static final int TEST_DRAWPILE_SIZE = 40;

    /** The size of the playpile generated in testing. */
    private static final int TEST_PLAYPILE_SIZE = 12;

    /** The max children of the table pane. */
    private static final int TABLE_PANE_MAX_CHILDREN = 6;

    /** The hand size used in testing. */
    private static final int TEST_HAND_SIZE = 3;

    /** The offset of selected cards. */
    private static final int SELECTED_OFFSET = -4;

    /** The maximum number of players. */
    private static final int NUM_PLAYERS = 4;

    /**
     * The number of cards used in a lot of tests
     * for number of face up, down or hand cards.
     */
    private static final int DEFAULT_NUM_CARDS = 3;

    /** An offset used to test resize listeners. */
    private static final int ARBITRARY_RESIZE_OFFSET = 100;

    @Override
    public void start(final Stage stage) throws IOException {
        this.stage = stage;

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("ClientGameTest.fxml"));
        controller = new ClientGameController();
        loader.setController(controller);
        Scene scene = new Scene(loader.load());
        stage.setTitle("Game");
        stage.setScene(scene);
        stage.show();
        WaitForAsyncUtils.waitForFxEvents();

        controller.setFields(new UserData("testUser", null), "testGame");
    }

    @Test
    void testInitialStateAfterInitialize() {
        verifyThat("#tablePane1", NodeMatchers.isVisible());
        Pane tablePane1 = lookup("#tablePane1").query();

        Pane drawPilePane = lookup("#drawPilePane").query();
        assertEquals(TEST_DRAWPILE_SIZE, drawPilePane.getChildren().size());

        Pane playPilePane = lookup("#playPilePane").query();
        assertEquals(TEST_PLAYPILE_SIZE, playPilePane.getChildren().size());

        verifyThat("#player1Label", LabeledMatchers.hasText("Isak"));
        verifyThat("#player2Label", LabeledMatchers.hasText("Jonas"));
        verifyThat("#player3Label", LabeledMatchers.hasText("Ashish"));
        verifyThat("#player4Label", LabeledMatchers.hasText("Pisit"));

        Pane handPane1 = lookup("#handPane1").query();
        assertEquals(TEST_HAND_SIZE, handPane1.getChildren().size());

        assertEquals(TABLE_PANE_MAX_CHILDREN, tablePane1.getChildren().size());

        Label player1Label = lookup("#player1Label").query();
        assertNotEquals(
            "-fx-background-color: transparent;",
            player1Label.getStyle());
    }

    @Test
    void testUpdateUIWithEmptyState() {
        UserGameState emptyState = new UserGameState(
                0,
                List.of(0L, 0L, 0L, 0L),
                0,
                0,
                null,
                Arrays.asList(0, 0, 0, 0),
                Arrays.asList(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()),
                Arrays.asList(0, 0, 0, 0),
                new ArrayList<>()
        );

        Platform.runLater(() -> controller.updateUI(emptyState));
        WaitForAsyncUtils.waitForFxEvents();

        Pane drawPilePane = lookup("#drawPilePane").query();
        assertTrue(drawPilePane.getChildren().isEmpty());

        Pane playPilePane = lookup("#playPilePane").query();
        assertTrue(playPilePane.getChildren().isEmpty());

        Pane handPane1 = lookup("#handPane1").query();
        assertTrue(handPane1.getChildren().isEmpty());

        Pane tablePane1 = lookup("#tablePane1").query();
        assertTrue(tablePane1.getChildren().isEmpty());

        Pane handPane2 = lookup("#handPane2").query();
        assertTrue(handPane2.getChildren().isEmpty());
    }

    @Test
    void testUpdateUIWithDifferentTurn() {
        UserGameState state = createSampleState(2);

        Platform.runLater(() -> controller.updateUI(state));
        WaitForAsyncUtils.waitForFxEvents();

        Label player3Label = lookup("#player3Label").query();
        assertNotEquals(
            "-fx-background-color: transparent;",
            player3Label.getStyle());

        Label player1Label = lookup("#player1Label").query();
        assertEquals(
            "-fx-background-color: transparent;",
            player1Label.getStyle());
    }

    @Test
    void testUpdateUIWithDifferentPileSizes() {
        final int differentDrawPileSize = 5;
        final int differentPlayPileSize = 3;
        UserGameState init = createSampleState(0);
        UserGameState state = new UserGameState(
                init.currentTurn(),
                List.of(0L, 0L, 0L, 0L),
                differentDrawPileSize,
                differentPlayPileSize,
                new PlayingCard(Rank.KING, Suit.CLUBS),
                init.tableFaceDown(),
                init.tableFaceUp(),
                init.handSizes(),
                init.cardHand()
        );

        Platform.runLater(() -> controller.updateUI(state));
        WaitForAsyncUtils.waitForFxEvents();

        Pane drawPilePane = lookup("#drawPilePane").query();
        assertEquals(differentDrawPileSize, drawPilePane.getChildren().size());

        Pane playPilePane = lookup("#playPilePane").query();
        assertEquals(differentPlayPileSize, playPilePane.getChildren().size());
    }

    @Test
    void testHandCardSelection() {
        Pane handPane1 = lookup("#handPane1").query();
        ImageView cardView = (ImageView) handPane1.getChildren().get(0);

        clickOn(cardView);
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(SELECTED_OFFSET, cardView.getTranslateY());
        assertTrue(cardView.getEffect() instanceof DropShadow);

        clickOn(cardView);
        WaitForAsyncUtils.waitForFxEvents();
        final int makeSureItWorksDelay = 1;
        WaitForAsyncUtils.sleep(makeSureItWorksDelay, TimeUnit.SECONDS);

        cardView = (ImageView) handPane1.getChildren().get(0);
        assertEquals(0.0, cardView.getTranslateY());
        assertNull(cardView.getEffect());
    }

    @Test
    void testFaceUpCardSelectionWhenHandEmpty() {
        UserGameState state = new UserGameState(
                0,
                List.of(0L, 0L, 0L, 0L),
                0,
                0,
                null,
                Arrays.asList(DEFAULT_NUM_CARDS, 0, 0, 0),
                Arrays.asList(
                    createSampleFaceUp(DEFAULT_NUM_CARDS),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()),
                Arrays.asList(0, 0, 0, 0),
                new ArrayList<>()
        );

        Platform.runLater(() -> controller.updateUI(state));
        WaitForAsyncUtils.waitForFxEvents();

        Pane tablePane1 = lookup("#tablePane1").query();
        ImageView faceUpView =
            (ImageView) tablePane1.getChildren().get(DEFAULT_NUM_CARDS);

        clickOn(faceUpView);
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(SELECTED_OFFSET, faceUpView.getTranslateY());
        assertTrue(faceUpView.getEffect() instanceof DropShadow);

        clickOn(faceUpView);
        WaitForAsyncUtils.waitForFxEvents();
        final int makeSureItWorksDelay = 1;
        WaitForAsyncUtils.sleep(makeSureItWorksDelay, TimeUnit.SECONDS);

        faceUpView =
            (ImageView) tablePane1.getChildren().get(DEFAULT_NUM_CARDS);
        assertEquals(0.0, faceUpView.getTranslateY());
        assertNull(faceUpView.getEffect());
    }

    @Test
    void testFaceDownCardSelectionWhenHandAndFaceUpEmpty() {
        UserGameState state = new UserGameState(
                0,
                List.of(0L, 0L, 0L, 0L),
                0,
                0,
                null,
                Arrays.asList(DEFAULT_NUM_CARDS, 0, 0, 0),
                Arrays.asList(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()),
                Arrays.asList(0, 0, 0, 0),
                new ArrayList<>()
        );

        Platform.runLater(() -> controller.updateUI(state));
        WaitForAsyncUtils.waitForFxEvents();

        Pane tablePane1 = lookup("#tablePane1").query();
        ImageView faceDownView = (ImageView) tablePane1.getChildren().get(0);

        clickOn(faceDownView);
        WaitForAsyncUtils.waitForFxEvents();
        faceDownView = (ImageView) tablePane1.getChildren().get(0);

        assertEquals(SELECTED_OFFSET, faceDownView.getTranslateY());
        assertTrue(faceDownView.getEffect() instanceof DropShadow);

        clickOn(faceDownView);
        WaitForAsyncUtils.waitForFxEvents();
        final int makeSureItWorksDelay = 1;
        WaitForAsyncUtils.sleep(makeSureItWorksDelay, TimeUnit.SECONDS);
        faceDownView = (ImageView) tablePane1.getChildren().get(0);

        assertEquals(0.0, faceDownView.getTranslateY());
        assertNull(faceDownView.getEffect());
    }

    @Test
    void testPlayPileClick() {
        Pane playPilePane = lookup("#playPilePane").query();
        ImageView topView = (ImageView) playPilePane.getChildren()
            .get(playPilePane.getChildren().size() - 1);

        clickOn(topView);
        WaitForAsyncUtils.waitForFxEvents();
    }

    @Test
    void testResizeTriggersSetup() {
        double originalWidth = stage.getWidth();
        Platform.runLater(() -> stage.setWidth(
            originalWidth + ARBITRARY_RESIZE_OFFSET));
        WaitForAsyncUtils.waitForFxEvents();

        Pane drawPilePane = lookup("#drawPilePane").query();
        assertEquals(TEST_DRAWPILE_SIZE, drawPilePane.getChildren().size());
    }

    @Test
    void testDifferentRotationsVisuals() {
        Pane tablePane2 = lookup("#tablePane2").query();
        List<ImageView> children = new ArrayList<>();
        for (var child : tablePane2.getChildren()) {
            children.add((ImageView) child);
        }

        assertEquals(
            children.get(0).getLayoutX(), children.get(1).getLayoutX());
    }

    private UserGameState createSampleState(final int currentTurn) {
        return new UserGameState(
                currentTurn,
                List.of(0L, 0L, 0L, 0L),
                TEST_DRAWPILE_SIZE,
                TEST_PLAYPILE_SIZE,
                new PlayingCard(Rank.JACK, Suit.DIAMONDS),
                Arrays.asList(
                    DEFAULT_NUM_CARDS,
                    DEFAULT_NUM_CARDS,
                    DEFAULT_NUM_CARDS,
                    DEFAULT_NUM_CARDS),
                createSampleFaceUpLists(),
                Arrays.asList(
                    DEFAULT_NUM_CARDS,
                    DEFAULT_NUM_CARDS,
                    DEFAULT_NUM_CARDS,
                    DEFAULT_NUM_CARDS),
                createSampleHand()
        );
    }

    private List<PlayingCard> createSampleHand() {
        return Arrays.asList(
                new PlayingCard(Rank.TEN, Suit.DIAMONDS),
                new PlayingCard(Rank.NINE, Suit.HEARTS),
                new PlayingCard(Rank.EIGHT, Suit.CLUBS)
        );
    }

    private List<List<PlayingCard>> createSampleFaceUpLists() {
        return Arrays.asList(
                Arrays.asList(
                        new PlayingCard(Rank.ACE, Suit.HEARTS),
                        new PlayingCard(Rank.THREE, Suit.SPADES),
                        new PlayingCard(Rank.TWO, Suit.DIAMONDS)
                ),
                Arrays.asList(
                        new PlayingCard(Rank.EIGHT, Suit.SPADES),
                        new PlayingCard(Rank.EIGHT, Suit.CLUBS),
                        new PlayingCard(Rank.SIX, Suit.DIAMONDS)
                ),
                Arrays.asList(
                        new PlayingCard(Rank.KING, Suit.HEARTS),
                        new PlayingCard(Rank.NINE, Suit.HEARTS),
                        new PlayingCard(Rank.QUEEN, Suit.SPADES)
                ),
                Arrays.asList(
                        new PlayingCard(Rank.ACE, Suit.DIAMONDS),
                        new PlayingCard(Rank.THREE, Suit.CLUBS),
                        new PlayingCard(Rank.SEVEN, Suit.CLUBS)
                )
        );
    }

    private List<PlayingCard> createSampleFaceUp(final int size) {
        List<PlayingCard> faceUp = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            faceUp.add(new PlayingCard(
                Rank.values()[i], Suit.values()[i % NUM_PLAYERS]));
        }
        return faceUp;
    }
}

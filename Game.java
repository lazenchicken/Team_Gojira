import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

public class Game {

    private Player player1;
    private Player player2;
    private Player currentPlayer;
    private Board board;
    private int lastCaptureCount;

    // Start a new game with default names (also used by Tester).
    public void startGame() throws IOException {
        startGame("Player 1", "Player 2");
    }

    // Initialize a match without blocking for console or GUI input.
    public void startGame(String name1, String name2) throws IOException {
        ArrayList<Card> cards = CardDatabase.loadCards("ffxiv_cards.csv");
        if (cards == null || cards.size() < 10) {
            throw new IOException("You need at least 10 cards!");
        }

        name1 = name1.trim();
        name2 = name2.trim();
        if (name1.isEmpty()) name1 = "Player 1";
        if (name2.isEmpty()) name2 = "Player 2";

        player1 = new Player(name1, 1);
        player2 = new Player(name2, 2);
        board = new Board();
        dealCards(cards);
        currentPlayer = player1;
        lastCaptureCount = 0;
    }

    // Randomly distribute 5 cards to each player.
    private void dealCards(ArrayList<Card> cards) {
        ArrayList<Card> copyCards = new ArrayList<>(cards);
        Collections.shuffle(copyCards);
        for (int i = 0; i < 5; i++) {
            player1.addCard(copyCards.get(i));
            player2.addCard(copyCards.get(i + 5));
        }
    }

    public Board getBoard() {
        return board;
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public int getLastCaptureCount() {
        return lastCaptureCount;
    }

    public boolean isGameOver() {
        return board != null && board.isFull();
    }

    // Handle player's turn.
    public boolean takeTurn(int cardIndex, int row, int col) {
        if (board == null || currentPlayer == null || isGameOver()) {
            return false;
        }
        // Validate card index.
        if (cardIndex < 0 || cardIndex >= currentPlayer.getHandSize()) {
            return false;
        }
        Card card = currentPlayer.getCard(cardIndex);

        // Attempt placement using Board.placeCard().
        if (!board.placeCard(card, currentPlayer.getId(), row, col)) {
            return false;
        }

        currentPlayer.playCard(cardIndex);
        lastCaptureCount = CaptureRules.applyCaptures(board, row, col, currentPlayer.getId());
        if (!isGameOver()) {
            switchTurn();
        }
        return true;
    }

    // Alternate current player.
    public void switchTurn() {
        if (currentPlayer == player1) {
            currentPlayer = player2;
        } else {
            currentPlayer = player1;
        }
    }

    // Count cards owned on the board.
    public int countOwnedCards(int playerId) {
        int count = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                PlacedCard currentCard = board.getCell(row, col);
                if (currentCard != null && currentCard.getOwnerId() == playerId) {
                    count++;
                }
            }
        }
        return count;
    }

    // Include cards still held in the player's hand in the score.
    public int countTotalCards(int playerId) {
        Player player = (playerId == 1) ? player1 : player2;
        return countOwnedCards(playerId) + player.getHandSize();
    }

    // Return 1 or 2 for the winner, or 0 for a tie.
    public int getWinner() {
        int player1Count = countTotalCards(1);
        int player2Count = countTotalCards(2);
        if (player1Count > player2Count) {
            return 1;
        } else if (player1Count < player2Count) {
            return 2;
        } else {
            return 0;
        }
    }
}

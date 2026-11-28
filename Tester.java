import java.util.ArrayList;
import java.io.IOException;

public class Tester {

	public static void main(String[] args) {

		try {
			// ========================================================
			// DEV 1 TESTS (RICK) - CardDatabase, Card, Player
			// ========================================================
			// Load cards from CSV
			ArrayList<Card> cards = CardDatabase.loadCards("ffxiv_cards.csv");

			System.out.println("Cards loaded: " + cards.size());

			// Test finding a card by name
			Card testCard = CardDatabase.findByName(cards, "Dodo");

			if (testCard != null) {
				System.out.println("Found: " + testCard.getName());
			}

			// Create two players
			Player p1 = new Player("Player 1", 1);
			Player p2 = new Player("Player 2", 2);

			// Give each player 5 cards
			for (int i = 0; i < 5; i++) {
				p1.addCard(cards.get(i));
				p2.addCard(cards.get(i + 5));
			}

			// Display both hands
			System.out.println("\n--- PLAYER HANDS ---");
			p1.showHand();
			p2.showHand();

			// Test getCard (does not remove)
			System.out.println("\n--- GET CARD TEST ---");

			Card selected = p1.getCard(0);

			System.out.println("Selected: " + selected.getName());
			System.out.println("Hand size: " + p1.getHandSize());

			// Test playCard (removes card)
			System.out.println("\n--- PLAY CARD TEST ---");

			Card played = p1.playCard(0);

			System.out.println("Played: " + played.getName());
			System.out.println("Hand size: " + p1.getHandSize());

			// Test hand limit
			System.out.println("\n--- HAND LIMIT TEST ---");

			try {
				p2.addCard(cards.get(10));
			} catch (IllegalStateException e) {
				System.out.println("Correctly rejected: " + e.getMessage());
			}

			// Test null protection
			System.out.println("\n--- NULL CARD TEST ---");

			try {
				p1.addCard(null);
			} catch (IllegalArgumentException e) {
				System.out.println("Correctly rejected: " + e.getMessage());
			}

			// ========================================================
			// DEV 4 TESTS (BRENDEN) - Board
			// ========================================================
			System.out.println("\n--- BOARD INITIALIZATION & BOUNDARY TEST ---");
			Board board = new Board();
			System.out.println("New board isFull (expected false): " + board.isFull());
			System.out.println("Cell (0,0) isEmpty (expected true): " + board.isEmpty(0, 0));
			System.out.println("Out-of-bounds isEmpty(-1,0) (expected false): " + board.isEmpty(-1, 0));
			System.out.println("Out-of-bounds getCell(3,3) (expected null): " + board.getCell(3, 3));
			System.out.println("Null card placeCard (expected false): " + board.placeCard(null, 1, 0, 0));
			board.printBoard();

			System.out.println("\n--- BOARD PLACEMENT & COLLISION TEST ---");
			// Place the card P1 played earlier onto (0,0)
			boolean placed1 = board.placeCard(played, p1.getId(), 0, 0);
			System.out.println("Placed P1's " + played.getName() + " at (0,0) (expected true): " + placed1);
			System.out.println("Cell (0,0) isEmpty now (expected false): " + board.isEmpty(0, 0));

			// Try placing P2's card onto occupied (0,0)
			boolean collision = board.placeCard(p2.getCard(0), p2.getId(), 0, 0);
			System.out.println("Collision placeCard at (0,0) (expected false): " + collision);

			// ========================================================
			// DEV 2 TESTS (MARCO) - PlacedCard & CaptureRules
			// ========================================================
			System.out.println("\n--- PLACEDCARD & CAPTURERULES TEST ---");
			PlacedCard cell00 = board.getCell(0, 0);
			System.out.println("PlacedCard at (0,0): " + cell00.getCard().getName()
					+ " | Owner ID: " + cell00.getOwnerId());

			// Place a stronger P2 card at (0,1) to test left-neighbor capture against (0,0)
			// Using custom cards so capture outcome is 100% predictable regardless of CSV order
			Board captureBoard = new Board();
			Card weakCard = new Card("Weak Dodo", 1, 2, 2, 2, 2);
			Card strongCard = new Card("Strong Morbol", 1, 8, 8, 8, 8);

			captureBoard.placeCard(weakCard, 1, 0, 0);     // P1 at (0,0)
			captureBoard.placeCard(strongCard, 2, 0, 1);   // P2 at (0,1)
			int capturedCount = CaptureRules.applyCaptures(captureBoard, 0, 1, 2);

			System.out.println("Cards captured by P2 (expected 1): " + capturedCount);
			System.out.println("New owner of (0,0) (expected 2): " + captureBoard.getCell(0, 0).getOwnerId());
			captureBoard.printBoard();

			// ========================================================
			// DEV 4 FULL BOARD CHECK (BRENDEN)
			// ========================================================
			System.out.println("\n--- BOARD FULL TEST ---");
			int idx = 11;
			for (int r = 0; r < 3; r++) {
				for (int c = 0; c < 3; c++) {
					if (board.isEmpty(r, c)) {
						board.placeCard(cards.get(idx++), (idx % 2) + 1, r, c);
					}
				}
			}
			System.out.println("Board isFull after 9 cards (expected true): " + board.isFull());
			board.printBoard();

			// ========================================================
			// DEV 3 TESTS (YIYIN) - Game
			// ========================================================
			System.out.println("\n--- GAME INTEGRATION TEST ---");
			Game game = new Game();
			game.startGame();

			if (game.getCurrentPlayer() != null) {
				System.out.println("Starting player (expected Player 1): " + game.getCurrentPlayer().getName());
				boolean validTurn = game.takeTurn(0, 0, 0);
				System.out.println("P1 takeTurn(0, 0, 0) valid (expected true): " + validTurn);
				System.out.println("Next player (expected Player 2): " + game.getCurrentPlayer().getName());

				boolean occupiedTurn = game.takeTurn(0, 0, 0);
				System.out.println("P2 takeTurn on occupied (0,0) (expected false): " + occupiedTurn);
				System.out.println("P1 owned board cards: " + game.countOwnedCards(1));
				System.out.println("P2 owned board cards: " + game.countOwnedCards(2));
			}

			System.out.println("\n--- TESTING COMPLETE ---");

		} catch (IOException e) {
			System.out.println("Error loading cards: " + e.getMessage());
		}
	}
}

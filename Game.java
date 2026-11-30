
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class Game {

	private Player player1;
	private Player player2;
	private Player currentPlayer;
	private Board board;

	// Start a new game
	public void startGame() {
		ArrayList<Card> cards = null;
		try {
			// Load cards using CardDatabase
			cards = CardDatabase.loadCards("ffxiv_cards.csv");
		} catch (IOException e) {
			System.out.println("There was an error with loading your cards. ");
			return;
		}
		// Create two players
		player1 = new Player("Player 1", 1);
		player2 = new Player("Player 2", 2);
		// Create board
		board = new Board();
		// Shuffle and deal cards
		dealCards(cards);
		// Set Player 1 as current player
		currentPlayer = player1;
		// Start turn loop, stop when the board is full
		Scanner scanner = new Scanner(System.in);
		while (!board.isFull()) {
			board.printBoard();
			System.out.println(currentPlayer.getName());
			currentPlayer.showHand();

				int cardIndex = -1;
			while (true) {
				System.out.print("Which card would you like to use? (0-" + (currentPlayer.getHandSize() - 1) + "): ");
				if (scanner.hasNextInt()) {
					int input = scanner.nextInt();
					if (input <= (currentPlayer.getHandSize() - 1) && input >= 0) {
						cardIndex = input;
						break;
					} else {
						System.out
								.println("Please enter a number from 0 to " + (currentPlayer.getHandSize() - 1) + ".");
					}
				} else {
					System.out.println("Please enter a number from 0 to " + (currentPlayer.getHandSize() - 1) + ".");
					scanner.next();
				}
			}

			int row = -1;
			while (true) {
				System.out.print("Which row would you like to place the card?(0-2): ");
				if (scanner.hasNextInt()) {
					int input = scanner.nextInt();
					if (input <= 2 && input >= 0) {
						row = input;
						break;
					} else {
						System.out.println("Please enter a number from 0 to 2.");
					}
				} else {
					System.out.println("Please enter a number from 0 to 2.");
					scanner.next();
				}
			}

			int col = -1;
			while (true) {
				System.out.print("Which column would you like to place the card?(0-2): ");
				if (scanner.hasNextInt()) {
					int input = scanner.nextInt();
					if (input <= 2 && input >= 0) {
						col = input;
						break;
					} else {
						System.out.println("Please enter a number from 0 to 2.");
					}
				} else {
					System.out.println("Please enter a number from 0 to 2.");
					scanner.next();
				}
			}

			boolean vaild = takeTurn(cardIndex, row, col);
			if (vaild == false) {
				System.out.println("That was an invalid move, try again!");
			}

		}
		// Display winner
		board.printBoard();
		int winner = getWinner();
		if (winner == 1) {
			System.out.println("Congrats! Player 1 won!");
		} else if (winner == 2) {
			System.out.println("Congrats! Player 2 won!");
		} else {
			System.out.println("It was a tie!");
		}
	}

	// Randomly distribute 5 cards to each player
	private void dealCards(ArrayList<Card> cards) {
		// Check that at least 10 cards exist
		if (cards == null || cards.size() < 10) {
			System.out.println("You need at least 10 cards!");
			return;
		}
		// Copy card list
		ArrayList<Card> copyCards = new ArrayList<>(cards);
		// Shuffle using Collections.shuffle()
		Collections.shuffle(copyCards);
		// add 5 cards to each player's hand
		for (int i = 0; i < 5; i++) {
			player1.addCard(copyCards.get(0));
			copyCards.remove(0);
			player2.addCard(copyCards.get(0));
			copyCards.remove(0);
		}
	}

	// Returns current player
	public Player getCurrentPlayer() {
		return currentPlayer;
	}

	// Handle player's turn
	public boolean takeTurn(int cardIndex, int row, int col) {
		// Validate card index
		if (cardIndex < 0 || cardIndex >= currentPlayer.getHandSize()) {
			return false;
		}
		// Get selected card from current player
		Card card = currentPlayer.getCard(cardIndex);

		// Attempt placement using Board.placeCard()
		Boolean placeCard = board.placeCard(card, currentPlayer.getId(), row, col);

		// If invalid, return false
		if (placeCard == false) {
			return false;
		}

		// Remove card from player's hand
		currentPlayer.playCard(cardIndex);

		// Apply capture rules
		CaptureRules.applyCaptures(board, row, col, currentPlayer.getId());
		// Switch turns if board isn't full
		if (board.isFull() == false) {
			switchTurn();
		}
		// Return true if successful
		return true;
	}

	// Alternate current player
	public void switchTurn() {
		if (currentPlayer == player1) {
			currentPlayer = player2;
		} else {
			currentPlayer = player1;
		}

	}

	// Count cards owned on the board
	public int countOwnedCards(int playerId) {
		// Check all nine board cells
		int count = 0;
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				PlacedCard currentCard = board.getCell(row, col);
				// Count cards matching playerId
				if (currentCard != null && currentCard.getOwnerId() == playerId) {
					count++;
				}
			}
		}
		return count;
	}

	// Determine winner
	public int getWinner() {
		// Count both players' board cards + remaining cards in hands
		int player1Count = countOwnedCards(1) + player1.getHandSize();
		int player2Count = countOwnedCards(2) + player2.getHandSize();

		// Return 1 or 2 for winner
		if (player1Count > player2Count) {
			return 1;
		} else if (player1Count < player2Count) {
			return 2;
		}
		// Return 0 for a tie
		else {
			return 0;
		}
	}
}

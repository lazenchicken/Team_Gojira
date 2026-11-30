public class CaptureRules {
//called after card is placed on board

	public static int applyCaptures(Board board, int row, int col, int playerId) {
		int captured = 0;
//TODO: get new placed cared
		PlacedCard played = board.getCell(row, col);
		if (played == null || played.getOwnerId() != playerId) {
			return 0;
		}

		Card card = played.getCard();

// TODO: check up
		PlacedCard above = board.getCell(row - 1, col);
		if (above != null && tryCapture(board, row - 1, col, card.getUp(), above.getCard().getDown(), playerId)) {
			captured++;
		}
//TODO: check down
		PlacedCard below = board.getCell(row + 1, col);
		if (below != null && tryCapture(board, row + 1, col, card.getDown(), below.getCard().getUp(), playerId)) {
			captured++;
		}
//TODO: check left
		PlacedCard left = board.getCell(row, col - 1);
		if (left != null && tryCapture(board, row, col-1, card.getLeft(), left.getCard().getRight(), playerId)) {
			captured++;
		}
//TODO: check right
		PlacedCard right = board.getCell(row, col + 1);
		if (right != null && tryCapture(board, row, col+1, card.getRight(), right.getCard().getLeft(), playerId)) {
			captured++;
		}
		return captured;
	}

//checks if one neighbor card can be captured
	private static boolean tryCapture(Board board, int row, int col, int attack, int defense, int playerId) {
		// TODO: get neighbor card
		PlacedCard neighbor = board.getCell(row, col);
		if (neighbor == null) {
			return false;
		}
		// TODO: who owns card
		if (neighbor.getOwnerId() == playerId) {
			return false;
		}
		// TODO: Compare attack to defense and change ownership if loss
		// return true if captured
		if (attack > defense) {
			neighbor.setOwnerId(playerId);
			return true;
		}

		return false;
	}
}

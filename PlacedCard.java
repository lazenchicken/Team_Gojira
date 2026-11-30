public class PlacedCard {
	private Card card;
	private int ownerId;

	// constructor
	public PlacedCard(Card card, int ownerId) {
		this.card = card;
		this.ownerId = ownerId;
	}

	// get card
	public Card getCard() {
		return card;
	}

	// getOwnerId
	public int getOwnerId() {
		return ownerId;
	}

	// change ownership if card captured
	// setOwnerId
	public void setOwnerId(int ownerId) {
		this.ownerId = ownerId;
	}

}

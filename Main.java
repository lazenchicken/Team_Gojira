import javax.swing.SwingUtilities;

public class Main {

	public static void main(String[] args) {
		// event dispatch thread (EDT)
		SwingUtilities.invokeLater(() -> {

			Game game = new Game();

			game.startGame();

		});
	}
}

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Launch the game window on Swing's Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new BoardGUI());
    }
}

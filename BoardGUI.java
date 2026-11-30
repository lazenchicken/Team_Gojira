import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.JOptionPane;

public class BoardGUI extends JFrame {

	private Board board;
	private Player p1;
	private Player p2;
	private JPanel[][] cellPanels;
	private JPanel p1HandPanel;
	private JPanel p2HandPanel;
	private JLabel statusLabel;
	private JLabel p1ScoreLabel;
	private JLabel p2ScoreLabel;
	private JLabel turnLabel;
	private Game game;
	private int selectedCardIndex = -1;

	// FFXIV Triple Triad color palette
	private static final Color BG_PURPLE = new Color(75, 58, 92);
	private static final Color BOARD_TILE = new Color(224, 220, 210);
	private static final Color P1_BLUE = new Color(46, 98, 166);
	private static final Color P2_RED = new Color(166, 48, 48);
	private static final Color GOLD_TRIM = new Color(196, 164, 92);

	public BoardGUI(Game game, Board board, Player p1, Player p2) {
		this.game = game;
		this.board = board;
		this.p1 = p1;
		this.p2 = p2;

		setTitle("FFXIV Triple Triad");
		// setSize(950, 560);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		// setLocationRelativeTo(null);
		getContentPane().setBackground(BG_PURPLE);
		setLayout(new BorderLayout(15, 15));

		// Top status banner
		statusLabel = new JLabel("Triple Triad - Match Ready", SwingConstants.CENTER);
		statusLabel.setForeground(Color.WHITE);
		statusLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
		statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
		JPanel topPanel = new JPanel(new BorderLayout());

		topPanel.setBackground(BG_PURPLE);

		p1ScoreLabel = new JLabel("Player 1: 5");
		p2ScoreLabel = new JLabel("Player 2: 5");
		turnLabel = new JLabel("Turn 0 / 9", SwingConstants.CENTER);

		p1ScoreLabel.setForeground(Color.WHITE);
		p2ScoreLabel.setForeground(Color.WHITE);
		turnLabel.setForeground(Color.WHITE);

		Font scoreFont = new Font("SansSerif", Font.BOLD, 20);

		p1ScoreLabel.setFont(scoreFont);
		p2ScoreLabel.setFont(scoreFont);

		p1ScoreLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

		p2ScoreLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

		topPanel.add(p1ScoreLabel, BorderLayout.WEST);
		topPanel.add(statusLabel, BorderLayout.CENTER);
		topPanel.add(p2ScoreLabel, BorderLayout.EAST);
		topPanel.add(turnLabel, BorderLayout.SOUTH);

		add(topPanel, BorderLayout.NORTH);
		// Left: Player 1 Hand (Blue)
		p1HandPanel = createHandPanel(p1, P1_BLUE);
		add(p1HandPanel, BorderLayout.WEST);

		// Center: 3x3 Game Board
		JPanel gridContainer = new JPanel(new GridLayout(3, 3, 6, 6));
		gridContainer.setPreferredSize(new Dimension(540, 540));
		gridContainer.setBackground(new Color(90, 85, 80));
		gridContainer.setBorder(BorderFactory.createCompoundBorder(new LineBorder(GOLD_TRIM, 4),
				BorderFactory.createEmptyBorder(6, 6, 6, 6)));

		cellPanels = new JPanel[3][3];
		for (int r = 0; r < 3; r++) {
			for (int c = 0; c < 3; c++) {
				JPanel cell = new JPanel(new BorderLayout());

				// Store coordinates for the mouse listener
				final int row = r;
				final int col = c;

				// Make the board cell clickable
				cell.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseClicked(MouseEvent e) {
						handleCellClick(row, col);
					}
				});

				cell.setBackground(BOARD_TILE);
				cell.setBorder(new LineBorder(new Color(170, 165, 155), 2));
				cellPanels[r][c] = cell;
				gridContainer.add(cell);
			}
		}

		add(gridContainer, BorderLayout.CENTER);

		// Right: Player 2 Hand (Red)
		p2HandPanel = createHandPanel(p2, P2_RED);
		add(p2HandPanel, BorderLayout.EAST);

		JButton restartButton = new JButton("New Game");

		restartButton.addActionListener(e -> {
			game.startGame();

			// Close the previous window after successful initialization
			dispose();
		});

		JPanel bottomPanel = new JPanel();
		bottomPanel.setBackground(BG_PURPLE);
		bottomPanel.add(restartButton);
		add(bottomPanel, BorderLayout.SOUTH);

		refresh();
		// Calculate window size based on components
		pack();
		// Prevent the window from becoming too small
		setMinimumSize(getSize());
		// Center the window on the screen
		setLocationRelativeTo(null);
		// Display window
		setVisible(true);
	}

	private JPanel createHandPanel(Player player, Color teamColor) {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(BG_PURPLE);
		panel.setPreferredSize(new Dimension(210, 540));
		panel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
		return panel;
	}

	// Call this after any card placement or capture to redraw the window
	public void refresh() {
		// 1. Update 3x3 Board
		for (int r = 0; r < 3; r++) {
			for (int c = 0; c < 3; c++) {
				JPanel cell = cellPanels[r][c];
				cell.removeAll();
				PlacedCard pc = board.getCell(r, c);

				if (pc == null) {

					JLabel emptyLbl = new JLabel("(" + r + "," + c + ")", SwingConstants.CENTER);

					final int row = r;
					final int col = c;

					// Make the coordinate label clickable
					emptyLbl.addMouseListener(new MouseAdapter() {

						@Override
						public void mouseClicked(MouseEvent e) {
							handleCellClick(row, col);
						}
					});

					emptyLbl.setForeground(new Color(140, 135, 125));

					cell.setBackground(BOARD_TILE);
					cell.add(emptyLbl, BorderLayout.CENTER);

				} else {

					Color ownerColor = (pc.getOwnerId() == 1) ? P1_BLUE : P2_RED;

					cell.setBackground(ownerColor);

					cell.add(buildCardVisual(pc.getCard(), ownerColor), BorderLayout.CENTER);
				}
			}

		}

		// 2. Update Player Hands
		rebuildHand(p1HandPanel, p1, P1_BLUE);
		rebuildHand(p2HandPanel, p2, P2_RED);
		p1ScoreLabel.setText("Player 1: " + game.getPlayerScore(1));

		p2ScoreLabel.setText("Player 2: " + game.getPlayerScore(2));

		turnLabel.setText("Turn " + game.getTurnCount() + " / 9");
		revalidate();
		repaint();
	}

	private void rebuildHand(JPanel panel, Player player, Color teamColor) {
		panel.removeAll();
		JLabel header = new JLabel(player.getName().toUpperCase());
		header.setForeground(Color.WHITE);
		header.setFont(new Font("SansSerif", Font.BOLD, 14));
		header.setAlignmentX(Component.CENTER_ALIGNMENT);
		panel.add(header);
		panel.add(Box.createVerticalStrut(8));
		// below makes the cards selectable and
		// allows us to know the index of card being selected
		for (int i = 0; i < player.getHandSize(); i++) {

			final int index = i;
			Card c = player.getCard(i);
			JPanel cardBox = buildCardVisual(c, teamColor);
			cardBox.setMaximumSize(new Dimension(180, 75));
			JButton cardButton = new JButton();

			cardButton.setLayout(new BorderLayout());
			cardButton.add(cardBox, BorderLayout.CENTER);
			cardButton.setMaximumSize(new Dimension(180, 75));
			cardButton.setAlignmentX(Component.CENTER_ALIGNMENT);
			cardButton.setMargin(new Insets(0, 0, 0, 0));

			boolean active = !board.isFull() && player == game.getCurrentPlayer();
			cardButton.setEnabled(active);

			if (active && selectedCardIndex == index) {
				cardButton.setBorder(new LineBorder(Color.WHITE, 3));
			}
			// activates when clicking a button
			cardButton.addActionListener(e -> {
				if (player == game.getCurrentPlayer()) {
					selectedCardIndex = index;
					setStatus(player.getName() + " selected " + c.getName());
					refresh();
				}
			});

			panel.add(cardButton);
			panel.add(Box.createVerticalStrut(6));
		}
	}

	// Builds the classic diamond number layout (Up / Left-Right / Down)
	private JPanel buildCardVisual(Card c, Color bg) {
		JPanel cardPanel = new JPanel(new BorderLayout());
		cardPanel.setBackground(bg);
		cardPanel.setBorder(new LineBorder(GOLD_TRIM, 2));

		JLabel nameLbl = new JLabel(c.getName(), SwingConstants.CENTER);
		nameLbl.setForeground(Color.WHITE);
		nameLbl.setFont(new Font("SansSerif", Font.BOLD, 12));

		JLabel upLbl = new JLabel(String.valueOf(c.getUp()), SwingConstants.CENTER);
		JLabel downLbl = new JLabel(String.valueOf(c.getDown()), SwingConstants.CENTER);
		JLabel leftLbl = new JLabel("  " + c.getLeft(), SwingConstants.LEFT);
		JLabel rightLbl = new JLabel(c.getRight() + "  ", SwingConstants.RIGHT);

		for (JLabel lbl : new JLabel[] { upLbl, downLbl, leftLbl, rightLbl }) {
			lbl.setForeground(Color.WHITE);
			lbl.setFont(new Font("Monospaced", Font.BOLD, 15));
		}

		JPanel statsGrid = new JPanel(new BorderLayout());
		statsGrid.setOpaque(false);
		statsGrid.add(upLbl, BorderLayout.NORTH);
		statsGrid.add(leftLbl, BorderLayout.WEST);
		statsGrid.add(rightLbl, BorderLayout.EAST);
		statsGrid.add(downLbl, BorderLayout.SOUTH);

		cardPanel.add(nameLbl, BorderLayout.NORTH);
		cardPanel.add(statsGrid, BorderLayout.CENTER);
		return cardPanel;
	}

	private void handleCellClick(int row, int col) {

		if (board.isFull()) {

		    int winner = game.getWinner();

		    String message;

		    if (winner == 0) {
		        message = "Game Over - Draw!";
		    } else {
		        message = "Player " + winner + " wins!";
		    }

		    setStatus(message);

		    JOptionPane.showMessageDialog(
		        this,
		        message
		        + "\n\nPlayer 1: " + game.getPlayerScore(1)
		        + "\nPlayer 2: " + game.getPlayerScore(2),
		        "Match Complete",
		        JOptionPane.INFORMATION_MESSAGE
		    );

		} else {

		    setStatus(game.getCurrentPlayer().getName() + "'s turn");

		}

		if (selectedCardIndex == -1) {
			setStatus("Select a card first!");
			return;
		}

		boolean success = game.takeTurn(selectedCardIndex, row, col);
		if (!success) {
			setStatus("Invalid move. Try again.");
			return;
		}

		selectedCardIndex = -1;
		refresh();
		if (board.isFull()) {
			int winner = game.getWinner();
			if (winner == 0) {
				setStatus("Game Over - Draw!");
			} else {
				setStatus("Player " + winner + " wins!");
			}
		} else {
			setStatus(game.getCurrentPlayer().getName() + "'s turn");
		}
	}

	public void setStatus(String text) {
		statusLabel.setText(text);
	}
}

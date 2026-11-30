import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

public class BoardGUI extends JFrame {

    private Board board;
    private Player p1;
    private Player p2;
    private Player currentPlayer;
    private Game game; // Optional: routes moves through game.takeTurn() if provided

    private JPanel[][] cellPanels;
    private JPanel p1HandPanel;
    private JPanel p2HandPanel;
    private JLabel statusLabel;
    private JLabel scoreLabel;

    // Interactive selection & drag state
    private int selectedCardIndex = -1;
    private int draggingCardIndex = -1;
    private Card draggingCard = null;
    private Point dragPoint = null;
    private Point hoverCell = null;

    // FFXIV Triple Triad color palette
    private static final Color BG_PURPLE = new Color(75, 58, 92);
    private static final Color BOARD_TILE = new Color(224, 220, 210);
    private static final Color TILE_HOVER = new Color(245, 240, 200);
    private static final Color P1_BLUE = new Color(46, 98, 166);
    private static final Color P2_RED = new Color(166, 48, 48);
    private static final Color GOLD_TRIM = new Color(196, 164, 92);
    private static final Color SELECT_GLOW = new Color(255, 225, 90);

    // Constructor 1: Default constructor for one-line launch in Main.java
    public BoardGUI() {
        this(new Board(), new Player("Player 1", 1), new Player("Player 2", 2));
        try {
            ArrayList<Card> deck = CardDatabase.loadCards("ffxiv_cards.csv");
            Collections.shuffle(deck);
            for (int i = 0; i < 5; i++) {
                p1.addCard(deck.get(i));
                p2.addCard(deck.get(i + 5));
            }
            refresh();
        } catch (IOException e) {
            setStatus("Error loading cards: " + e.getMessage());
        }
    }

    // Constructor 2: Works standalone with existing Board + Players
    public BoardGUI(Board board, Player p1, Player p2) {
        this(board, p1, p2, null);
    }

    // Constructor 3: Connects directly to Yiyin's Game controller
    public BoardGUI(Board board, Player p1, Player p2, Game game) {
        this.board = board;
        this.p1 = p1;
        this.p2 = p2;
        this.game = game;
        this.currentPlayer = (game != null && game.getCurrentPlayer() != null)
                ? game.getCurrentPlayer() : p1;

        setTitle("FFXIV Triple Triad");
        setSize(980, 590);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_PURPLE);
        setLayout(new BorderLayout(15, 10));

        // Top Header: Turn Status + Live Score
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_PURPLE);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 5, 20));

        statusLabel = new JLabel(currentPlayer.getName() + "'s Turn — Click or Drag a Card", SwingConstants.CENTER);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        scoreLabel = new JLabel("P1: 5  |  P2: 5", SwingConstants.RIGHT);
        scoreLabel.setForeground(SELECT_GLOW);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        topBar.add(statusLabel, BorderLayout.CENTER);
        topBar.add(scoreLabel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Left: Player 1 Hand (Blue)
        p1HandPanel = createHandPanel();
        add(p1HandPanel, BorderLayout.WEST);

        // Center: 3x3 Game Board
        JPanel gridContainer = new JPanel(new GridLayout(3, 3, 6, 6));
        gridContainer.setBackground(new Color(90, 85, 80));
        gridContainer.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(GOLD_TRIM, 4),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        cellPanels = new JPanel[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                final int row = r;
                final int col = c;
                JPanel cell = new JPanel(new BorderLayout());
                cell.setBackground(BOARD_TILE);
                cell.setBorder(new LineBorder(new Color(170, 165, 155), 2));

                // Click-to-place & hover feedback on board cells
                cell.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (selectedCardIndex != -1) {
                            attemptMove(selectedCardIndex, row, col);
                        }
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (board.isEmpty(row, col) && (selectedCardIndex != -1 || draggingCard != null)) {
                            hoverCell = new Point(row, col);
                            cell.setBackground(TILE_HOVER);
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (hoverCell != null && hoverCell.x == row && hoverCell.y == col) {
                            hoverCell = null;
                        }
                        if (board.isEmpty(row, col)) {
                            cell.setBackground(BOARD_TILE);
                        }
                    }
                });

                cellPanels[r][c] = cell;
                gridContainer.add(cell);
            }
        }
        add(gridContainer, BorderLayout.CENTER);

        // Right: Player 2 Hand (Red)
        p2HandPanel = createHandPanel();
        add(p2HandPanel, BorderLayout.EAST);

        // GlassPane for rendering floating card while dragging
        setupDragOverlay();

        refresh();
        setVisible(true);
    }

    private JPanel createHandPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_PURPLE);
        panel.setPreferredSize(new Dimension(215, 500));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        return panel;
    }

    private void setupDragOverlay() {
        JComponent glass = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                if (draggingCard != null && dragPoint != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int w = 130;
                    int h = 75;
                    int x = dragPoint.x - w / 2;
                    int y = dragPoint.y - h / 2;

                    Color teamColor = (currentPlayer.getId() == 1) ? P1_BLUE : P2_RED;
                    g2.setColor(new Color(teamColor.getRed(), teamColor.getGreen(), teamColor.getBlue(), 215));
                    g2.fillRoundRect(x, y, w, h, 10, 10);

                    g2.setColor(SELECT_GLOW);
                    g2.setStroke(new BasicStroke(2.5f));
                    g2.drawRoundRect(x, y, w, h, 10, 10);

                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                    g2.drawString(draggingCard.getName(), x + 10, y + 18);

                    g2.setFont(new Font("Monospaced", Font.BOLD, 14));
                    g2.drawString(String.valueOf(draggingCard.getUp()), x + w / 2 - 4, y + 36);
                    g2.drawString(draggingCard.getLeft() + "     " + draggingCard.getRight(), x + 28, y + 52);
                    g2.drawString(String.valueOf(draggingCard.getDown()), x + w / 2 - 4, y + 68);
                    g2.dispose();
                }
            }
        };
        glass.setOpaque(false);
        setGlassPane(glass);
        glass.setVisible(true);
    }

    // Executes placement, captures, and turn switching
    private void attemptMove(int cardIndex, int row, int col) {
        if (board.isFull() || !board.isEmpty(row, col)) {
            return;
        }
        if (cardIndex < 0 || cardIndex >= currentPlayer.getHandSize()) {
            return;
        }

        boolean moveSuccess = false;
        int captured = 0;

        if (game != null) {
            moveSuccess = game.takeTurn(cardIndex, row, col);
            if (moveSuccess && game.getCurrentPlayer() != null) {
                currentPlayer = game.getCurrentPlayer();
            }
        } else {
            // Standalone execution using Board + Player + CaptureRules
            Card chosen = currentPlayer.getCard(cardIndex);
            if (board.placeCard(chosen, currentPlayer.getId(), row, col)) {
                currentPlayer.playCard(cardIndex);
                captured = CaptureRules.applyCaptures(board, row, col, currentPlayer.getId());
                currentPlayer = (currentPlayer == p1) ? p2 : p1;
                moveSuccess = true;
            }
        }

        if (moveSuccess) {
            selectedCardIndex = -1;
            refresh();

            if (board.isFull()) {
                announceWinner();
            } else {
                String captureMsg = (captured > 0) ? " (Captured " + captured + "!)" : "";
                setStatus(currentPlayer.getName() + "'s Turn" + captureMsg + " — Click or Drag a Card");
            }
        }
    }

    private void announceWinner() {
        int p1Total = countTotalCards(1, p1);
        int p2Total = countTotalCards(2, p2);
        scoreLabel.setText("P1: " + p1Total + "  |  P2: " + p2Total);

        String result;
        if (p1Total > p2Total) {
            result = "Game Over! Player 1 Wins (" + p1Total + " to " + p2Total + ")";
        } else if (p2Total > p1Total) {
            result = "Game Over! Player 2 Wins (" + p2Total + " to " + p1Total + ")";
        } else {
            result = "Game Over! It's a Tie (" + p1Total + " to " + p2Total + ")";
        }
        setStatus(result);
        JOptionPane.showMessageDialog(this, result, "Match Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    private int countTotalCards(int playerId, Player player) {
        int count = player.getHandSize();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                PlacedCard pc = board.getCell(r, c);
                if (pc != null && pc.getOwnerId() == playerId) {
                    count++;
                }
            }
        }
        return count;
    }

    // Redraws board tiles, player hands, and scores
    public void refresh() {
        // 1. Update 3x3 Board
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                JPanel cell = cellPanels[r][c];
                cell.removeAll();
                PlacedCard pc = board.getCell(r, c);

                if (pc == null) {
                    JLabel emptyLbl = new JLabel("(" + r + "," + c + ")", SwingConstants.CENTER);
                    emptyLbl.setForeground(new Color(140, 135, 125));
                    cell.setBackground(BOARD_TILE);
                    cell.add(emptyLbl, BorderLayout.CENTER);
                } else {
                    Color ownerColor = (pc.getOwnerId() == 1) ? P1_BLUE : P2_RED;
                    cell.setBackground(ownerColor);
                    cell.add(buildCardVisual(pc.getCard(), ownerColor, false), BorderLayout.CENTER);
                }
            }
        }

        // 2. Update Player Hands
        rebuildHand(p1HandPanel, p1, P1_BLUE);
        rebuildHand(p2HandPanel, p2, P2_RED);

        // 3. Update Live Score
        scoreLabel.setText("P1: " + countTotalCards(1, p1) + "  |  P2: " + countTotalCards(2, p2));

        revalidate();
        repaint();
    }

    private void rebuildHand(JPanel panel, Player player, Color teamColor) {
        panel.removeAll();
        boolean isActiveTurn = (player == currentPlayer) && !board.isFull();

        JLabel header = new JLabel(player.getName().toUpperCase() + (isActiveTurn ? " *" : ""));
        header.setForeground(isActiveTurn ? SELECT_GLOW : Color.LIGHT_GRAY);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(header);
        panel.add(Box.createVerticalStrut(8));

        java.util.List<Card> hand = player.getHand();
        for (int i = 0; i < hand.size(); i++) {
            final int cardIdx = i;
            Card c = hand.get(i);
            boolean isSelected = isActiveTurn && (selectedCardIndex == i);

            JPanel cardBox = buildCardVisual(c, teamColor, isSelected);
            cardBox.setMaximumSize(new Dimension(185, 76));

            if (isActiveTurn) {
                cardBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                attachHandMouseListeners(cardBox, cardIdx, c);
            }

            panel.add(cardBox);
            panel.add(Box.createVerticalStrut(6));
        }
    }

    private void attachHandMouseListeners(JPanel cardBox, int cardIdx, Card card) {
        MouseAdapter adapter = new MouseAdapter() {
            private Point pressStart;

            @Override
            public void mousePressed(MouseEvent e) {
                pressStart = e.getPoint();
                draggingCardIndex = cardIdx;
                draggingCard = card;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggingCard != null) {
                    dragPoint = SwingUtilities.convertPoint(cardBox, e.getPoint(), getGlassPane());
                    highlightHoveredBoardCell(dragPoint);
                    getGlassPane().repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                Point releasePoint = SwingUtilities.convertPoint(cardBox, e.getPoint(), getGlassPane());
                boolean wasDragged = pressStart != null && pressStart.distance(e.getPoint()) > 10;

                // Clear drag visuals
                draggingCard = null;
                dragPoint = null;
                clearBoardHover();
                getGlassPane().repaint();

                if (wasDragged) {
                    Point targetCell = getCellAtGlassPoint(releasePoint);
                    if (targetCell != null) {
                        attemptMove(draggingCardIndex, targetCell.x, targetCell.y);
                    }
                } else {
                    // Treat short press+release as a click toggle
                    selectedCardIndex = (selectedCardIndex == cardIdx) ? -1 : cardIdx;
                    refresh();
                }
                draggingCardIndex = -1;
            }
        };

        cardBox.addMouseListener(adapter);
        cardBox.addMouseMotionListener(adapter);
    }

    private Point getCellAtGlassPoint(Point glassPt) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                JPanel cell = cellPanels[r][c];
                Point topLeft = SwingUtilities.convertPoint(cell, 0, 0, getGlassPane());
                Rectangle bounds = new Rectangle(topLeft.x, topLeft.y, cell.getWidth(), cell.getHeight());
                if (bounds.contains(glassPt)) {
                    return new Point(r, c);
                }
            }
        }
        return null;
    }

    private void highlightHoveredBoardCell(Point glassPt) {
        Point target = getCellAtGlassPoint(glassPt);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board.isEmpty(r, c)) {
                    boolean isTarget = (target != null && target.x == r && target.y == c);
                    cellPanels[r][c].setBackground(isTarget ? TILE_HOVER : BOARD_TILE);
                }
            }
        }
    }

    private void clearBoardHover() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board.isEmpty(r, c)) {
                    cellPanels[r][c].setBackground(BOARD_TILE);
                }
            }
        }
    }

    // Builds the classic diamond number layout (Up / Left-Right / Down)
    private JPanel buildCardVisual(Card c, Color bg, boolean isSelected) {
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(bg);
        cardPanel.setBorder(new LineBorder(isSelected ? SELECT_GLOW : GOLD_TRIM, isSelected ? 3 : 2));

        JLabel nameLbl = new JLabel(c.getName(), SwingConstants.CENTER);
        nameLbl.setForeground(Color.WHITE);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel upLbl = new JLabel(String.valueOf(c.getUp()), SwingConstants.CENTER);
        JLabel downLbl = new JLabel(String.valueOf(c.getDown()), SwingConstants.CENTER);
        JLabel leftLbl = new JLabel("  " + c.getLeft(), SwingConstants.LEFT);
        JLabel rightLbl = new JLabel(c.getRight() + "  ", SwingConstants.RIGHT);

        for (JLabel lbl : new JLabel[]{upLbl, downLbl, leftLbl, rightLbl}) {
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

    public void setStatus(String text) {
        statusLabel.setText(text);
    }
}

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

    // Screen navigation via CardLayout (no extra classes needed)
    private CardLayout screenLayout;
    private JPanel mainContainer;
    private static final String SCREEN_INTRO = "INTRO";
    private static final String SCREEN_RULES = "RULES";
    private static final String SCREEN_NAMES = "NAMES";
    private static final String SCREEN_GAME  = "GAME";

    private JTextField p1NameField;
    private JTextField p2NameField;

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
    private static final Color BG_PURPLE   = new Color(75, 58, 92);
    private static final Color PANEL_DARK  = new Color(52, 40, 66);
    private static final Color BOARD_TILE  = new Color(224, 220, 210);
    private static final Color TILE_HOVER  = new Color(245, 240, 200);
    private static final Color P1_BLUE     = new Color(46, 98, 166);
    private static final Color P2_RED      = new Color(166, 48, 48);
    private static final Color GOLD_TRIM   = new Color(196, 164, 92);
    private static final Color SELECT_GLOW = new Color(255, 225, 90);

    // Constructor 1: Default constructor for one-line launch in Main.java (starts at Intro Screen)
    public BoardGUI() {
        initWindow();
        screenLayout.show(mainContainer, SCREEN_INTRO);
        setVisible(true);
    }

    // Constructor 2: Works standalone with existing Board + Players (jumps straight to Game Screen)
    public BoardGUI(Board board, Player p1, Player p2) {
        this(board, p1, p2, null);
    }

    // Constructor 3: Connects directly to Game controller (jumps straight to Game Screen)
    public BoardGUI(Board board, Player p1, Player p2, Game game) {
        this.board = board;
        this.p1 = p1;
        this.p2 = p2;
        this.game = game;
        this.currentPlayer = (game != null && game.getCurrentPlayer() != null)
                ? game.getCurrentPlayer() : p1;

        initWindow();
        refresh();
        screenLayout.show(mainContainer, SCREEN_GAME);
        setVisible(true);
    }

    // Sets up the JFrame and registers all 4 screens in CardLayout
    private void initWindow() {
        setTitle("FFXIV Triple Triad");
        setSize(980, 610);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        screenLayout = new CardLayout();
        mainContainer = new JPanel(screenLayout);
        mainContainer.setBackground(BG_PURPLE);

        mainContainer.add(buildIntroScreen(), SCREEN_INTRO);
        mainContainer.add(buildRulesScreen(), SCREEN_RULES);
        mainContainer.add(buildNameEntryScreen(), SCREEN_NAMES);
        mainContainer.add(buildGameScreen(), SCREEN_GAME);

        setContentPane(mainContainer);
        setupDragOverlay();
    }

    
    
    // ========================================================
    // SCREEN 1: INTRO / TITLE SCREEN
    // ========================================================
    
    private JPanel buildIntroScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_PURPLE);
        panel.setBorder(new LineBorder(GOLD_TRIM, 4));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(12, 20, 12, 20);

        JLabel subtitle = new JLabel("FINAL FANTASY XIV");
        subtitle.setForeground(GOLD_TRIM);
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        gbc.gridy = 0;
        panel.add(subtitle, gbc);

        JLabel title = new JLabel("TRIPLE TRIAD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Serif", Font.BOLD, 54));
        gbc.gridy = 1;
        panel.add(title, gbc);

        JLabel tagline = new JLabel("Outsmart your opponent on a 3x3 grid and capture their cards.");
        tagline.setForeground(new Color(225, 220, 235));
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 16));
        gbc.gridy = 2;
        gbc.insets = new Insets(5, 20, 30, 20);
        panel.add(tagline, gbc);

        JButton startBtn = createStyledButton("PLAY GAME", P1_BLUE, 240, 50);
        startBtn.addActionListener(e -> screenLayout.show(mainContainer, SCREEN_NAMES));
        gbc.gridy = 3;
        gbc.insets = new Insets(10, 20, 10, 20);
        panel.add(startBtn, gbc);

        JButton rulesBtn = createStyledButton("RULES & GUIDE", PANEL_DARK, 240, 50);
        rulesBtn.addActionListener(e -> screenLayout.show(mainContainer, SCREEN_RULES));
        gbc.gridy = 4;
        panel.add(rulesBtn, gbc);

        return panel;
    }

    
    
    // ========================================================
    // SCREEN 2: RULES / GUIDE SCREEN
    // ========================================================
    
    private JPanel buildRulesScreen() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BG_PURPLE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(GOLD_TRIM, 4),
                BorderFactory.createEmptyBorder(25, 45, 25, 45)
        ));

        JLabel header = new JLabel("HOW TO PLAY TRIPLE TRIAD", SwingConstants.CENTER);
        header.setForeground(SELECT_GLOW);
        header.setFont(new Font("Serif", Font.BOLD, 32));
        panel.add(header, BorderLayout.NORTH);

        JPanel contentBox = new JPanel();
        contentBox.setLayout(new BoxLayout(contentBox, BoxLayout.Y_AXIS));
        contentBox.setBackground(PANEL_DARK);
        contentBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(GOLD_TRIM, 2),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        String[] rules = {
            "1. OBJECTIVE: Control more cards than your opponent when all 9 board squares are filled.",
            "2. THE HANDS: Each player starts with 5 cards (Blue for Player 1, Red for Player 2).",
            "3. CARD RANKS: Every card has 4 numbers (Top, Right, Bottom, Left) representing side strength.",
            "4. CAPTURING: Place a card next to an opponent's card. If your touching number is strictly HIGHER than their touching number, you flip that card to your color!",
            "5. SCORING: Your final score equals the cards you own on the board PLUS any unplayed card remaining in your hand.",
            "6. CONTROLS: Either click a card in your hand and click an empty board square, OR drag and drop a card directly onto the grid."
        };

        for (String rule : rules) {
            JLabel lbl = new JLabel("<html><body style='width: 740px;'>" + rule + "</body></html>");
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 15));
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentBox.add(lbl);
            contentBox.add(Box.createVerticalStrut(14));
        }

        panel.add(contentBox, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        bottomBar.setBackground(BG_PURPLE);

        JButton backBtn = createStyledButton("BACK TO TITLE", PANEL_DARK, 200, 45);
        backBtn.addActionListener(e -> screenLayout.show(mainContainer, SCREEN_INTRO));

        JButton playBtn = createStyledButton("START MATCH", P1_BLUE, 200, 45);
        playBtn.addActionListener(e -> screenLayout.show(mainContainer, SCREEN_NAMES));

        bottomBar.add(backBtn);
        bottomBar.add(playBtn);
        panel.add(bottomBar, BorderLayout.SOUTH);

        return panel;
    }

    
    
    // ========================================================
    // SCREEN 3: ENTER YOUR NAME SCREEN
    // ========================================================
    
    private JPanel buildNameEntryScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_PURPLE);
        panel.setBorder(new LineBorder(GOLD_TRIM, 4));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 15, 12, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("ENTER PLAYER NAMES", SwingConstants.CENTER);
        title.setForeground(SELECT_GLOW);
        title.setFont(new Font("Serif", Font.BOLD, 32));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 15, 25, 15);
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 15, 10, 15);

        // Player 1 Input
        JLabel p1Label = new JLabel("Player 1 (Blue):");
        p1Label.setForeground(Color.WHITE);
        p1Label.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(p1Label, gbc);

        p1NameField = new JTextField("Player 1", 16);
        styleNameField(p1NameField, P1_BLUE);
        gbc.gridx = 1;
        panel.add(p1NameField, gbc);

        // Player 2 Input
        JLabel p2Label = new JLabel("Player 2 (Red):");
        p2Label.setForeground(Color.WHITE);
        p2Label.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(p2Label, gbc);

        p2NameField = new JTextField("Player 2", 16);
        styleNameField(p2NameField, P2_RED);
        gbc.gridx = 1;
        panel.add(p2NameField, gbc);

        // Buttons Row
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnRow.setBackground(BG_PURPLE);

        JButton backBtn = createStyledButton("BACK", PANEL_DARK, 150, 45);
        backBtn.addActionListener(e -> screenLayout.show(mainContainer, SCREEN_INTRO));

        JButton beginBtn = createStyledButton("DEAL CARDS", P1_BLUE, 180, 45);
        beginBtn.addActionListener(e -> startNewMatchWithNames());

        btnRow.add(backBtn);
        btnRow.add(beginBtn);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 15, 10, 15);
        panel.add(btnRow, gbc);

        return panel;
    }

    private void styleNameField(JTextField field, Color borderColor) {
        field.setFont(new Font("SansSerif", Font.BOLD, 16));
        field.setForeground(Color.WHITE);
        field.setBackground(PANEL_DARK);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(borderColor, 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    private JButton createStyledButton(String text, Color bg, int width, int height) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(width, height));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new LineBorder(GOLD_TRIM, 2));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // Initializes Board, Players with entered names, and deals 5 cards each
    private void startNewMatchWithNames() {
        String name1 = p1NameField.getText().trim();
        String name2 = p2NameField.getText().trim();
        if (name1.isEmpty()) name1 = "Player 1";
        if (name2.isEmpty()) name2 = "Player 2";

        this.board = new Board();
        this.p1 = new Player(name1, 1);
        this.p2 = new Player(name2, 2);
        this.currentPlayer = p1;
        this.selectedCardIndex = -1;

        try {
            ArrayList<Card> deck = CardDatabase.loadCards("ffxiv_cards.csv");
            Collections.shuffle(deck);
            for (int i = 0; i < 5; i++) {
                p1.addCard(deck.get(i));
                p2.addCard(deck.get(i + 5));
            }
            refresh();
            setStatus(currentPlayer.getName() + "'s Turn — Click or Drag a Card");
            screenLayout.show(mainContainer, SCREEN_GAME);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading ffxiv_cards.csv: " + e.getMessage(),
                    "Card Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    
    
    // ========================================================
    // SCREEN 4: ACTIVE 3x3 TRIPLE TRIAD BOARD SCREEN
    // ========================================================
    
    private JPanel buildGameScreen() {
        JPanel gamePanel = new JPanel(new BorderLayout(15, 10));
        gamePanel.setBackground(BG_PURPLE);

        // Top Header: Rules shortcut + Turn Status + Live Score
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_PURPLE);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 5, 20));

        JButton menuBtn = createStyledButton("MENU", PANEL_DARK, 85, 32);
        menuBtn.addActionListener(e -> screenLayout.show(mainContainer, SCREEN_INTRO));

        statusLabel = new JLabel("Match Ready", SwingConstants.CENTER);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        scoreLabel = new JLabel("P1: 5  |  P2: 5", SwingConstants.RIGHT);
        scoreLabel.setForeground(SELECT_GLOW);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        topBar.add(menuBtn, BorderLayout.WEST);
        topBar.add(statusLabel, BorderLayout.CENTER);
        topBar.add(scoreLabel, BorderLayout.EAST);
        gamePanel.add(topBar, BorderLayout.NORTH);

        // Left: Player 1 Hand (Blue)
        p1HandPanel = createHandPanel();
        gamePanel.add(p1HandPanel, BorderLayout.WEST);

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

                cell.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (selectedCardIndex != -1) {
                            attemptMove(selectedCardIndex, row, col);
                        }
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (board != null && board.isEmpty(row, col)
                                && (selectedCardIndex != -1 || draggingCard != null)) {
                            hoverCell = new Point(row, col);
                            cell.setBackground(TILE_HOVER);
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (hoverCell != null && hoverCell.x == row && hoverCell.y == col) {
                            hoverCell = null;
                        }
                        if (board != null && board.isEmpty(row, col)) {
                            cell.setBackground(BOARD_TILE);
                        }
                    }
                });

                cellPanels[r][c] = cell;
                gridContainer.add(cell);
            }
        }
        gamePanel.add(gridContainer, BorderLayout.CENTER);

        // Right: Player 2 Hand (Red)
        p2HandPanel = createHandPanel();
        gamePanel.add(p2HandPanel, BorderLayout.EAST);

        return gamePanel;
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
                if (draggingCard != null && dragPoint != null && currentPlayer != null) {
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
        if (board == null || board.isFull() || !board.isEmpty(row, col)) {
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
        scoreLabel.setText(p1.getName() + ": " + p1Total + "  |  " + p2.getName() + ": " + p2Total);

        String result;
        if (p1Total > p2Total) {
            result = "Game Over! " + p1.getName() + " Wins (" + p1Total + " to " + p2Total + ")";
        } else if (p2Total > p1Total) {
            result = "Game Over! " + p2.getName() + " Wins (" + p2Total + " to " + p1Total + ")";
        } else {
            result = "Game Over! It's a Tie (" + p1Total + " to " + p2Total + ")";
        }
        setStatus(result);

        int choice = JOptionPane.showOptionDialog(
                this,
                result + "\nWould you like to play again?",
                "Match Complete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"Play Again", "Main Menu"},
                "Play Again"
        );

        if (choice == JOptionPane.YES_OPTION) {
            startNewMatchWithNames();
        } else {
            screenLayout.show(mainContainer, SCREEN_INTRO);
        }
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
        if (board == null || p1 == null || p2 == null) {
            return;
        }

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

        // 3. Update Live Score with custom player names
        scoreLabel.setText(p1.getName() + ": " + countTotalCards(1, p1)
                + "  |  " + p2.getName() + ": " + countTotalCards(2, p2));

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
                if (board != null && board.isEmpty(r, c)) {
                    boolean isTarget = (target != null && target.x == r && target.y == c);
                    cellPanels[r][c].setBackground(isTarget ? TILE_HOVER : BOARD_TILE);
                }
            }
        }
    }

    private void clearBoardHover() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board != null && board.isEmpty(r, c)) {
                    cellPanels[r][c].setBackground(BOARD_TILE);
                }
            }
        }
    }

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

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class BoardGUI extends JFrame {

    private Board board;
    private Player p1;
    private Player p2;
    private JPanel[][] cellPanels;
    private JPanel p1HandPanel;
    private JPanel p2HandPanel;
    private JLabel statusLabel;

    // FFXIV Triple Triad color palette
    private static final Color BG_PURPLE = new Color(75, 58, 92);
    private static final Color BOARD_TILE = new Color(224, 220, 210);
    private static final Color P1_BLUE = new Color(46, 98, 166);
    private static final Color P2_RED = new Color(166, 48, 48);
    private static final Color GOLD_TRIM = new Color(196, 164, 92);

    public BoardGUI(Board board, Player p1, Player p2) {
        this.board = board;
        this.p1 = p1;
        this.p2 = p2;

        setTitle("FFXIV Triple Triad");
        setSize(950, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_PURPLE);
        setLayout(new BorderLayout(15, 15));

        // Top status banner
        statusLabel = new JLabel("Triple Triad - Match Ready", SwingConstants.CENTER);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(statusLabel, BorderLayout.NORTH);

        // Left: Player 1 Hand (Blue)
        p1HandPanel = createHandPanel(p1, P1_BLUE);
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
                JPanel cell = new JPanel(new BorderLayout());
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

        refresh();
        setVisible(true);
    }

    private JPanel createHandPanel(Player player, Color teamColor) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_PURPLE);
        panel.setPreferredSize(new Dimension(210, 480));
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

        for (Card c : player.getHand()) {
            JPanel cardBox = buildCardVisual(c, teamColor);
            cardBox.setMaximumSize(new Dimension(180, 75));
            panel.add(cardBox);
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

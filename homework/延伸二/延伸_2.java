import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class 延伸_2 extends JFrame {
    // 集中宣告常用顏色與字體常數
    private static final Color PLAYER_BLUE = new Color(26, 102, 204);
    private static final Color DEALER_RED = new Color(214, 48, 49);
    private static final Color DRAW_GRAY = new Color(99, 110, 114);
    private static final Color TEXT_DARK = new Color(45, 52, 54);
    private static final Color BG_LIGHT = new Color(245, 246, 248);

    private static final String FONT_NAME = "Microsoft JhengHei";
    private static final Font TITLE_FONT = new Font(FONT_NAME, Font.BOLD, 18);
    private static final Font RESULT_FONT = new Font(FONT_NAME, Font.BOLD, 22);
    private static final Font STATS_FONT = new Font(FONT_NAME, Font.BOLD, 14);
    private static final Font BUTTON_FONT = new Font(FONT_NAME, Font.BOLD, 16);

    // 遊戲狀態變數
    private int wins = 0;
    private int losses = 0;
    private int draws = 0;
    private final Random random = new Random();

    // UI 元件
    private final DicePanel pDie1 = new DicePanel(PLAYER_BLUE); // 玩家藍色骰子
    private final DicePanel pDie2 = new DicePanel(PLAYER_BLUE);
    private final DicePanel dDie1 = new DicePanel(DEALER_RED);  // 莊家紅色骰子
    private final DicePanel dDie2 = new DicePanel(DEALER_RED);

    private final JLabel playerTitle = new JLabel("玩家", SwingConstants.CENTER);
    private final JLabel dealerTitle = new JLabel("莊家", SwingConstants.CENTER);

    private final JLabel resultLabel = new JLabel("準備開始！請擲骰子", SwingConstants.CENTER);
    private final JLabel statsLabel = new JLabel("勝0 敗0 和0", SwingConstants.CENTER);

    private final JButton rollButton = new JButton("擲骰子");

    public 延伸_2() {
        setTitle("骰子對戰 (豹子規則)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 420);
        setLocationRelativeTo(null); // 視窗置中
        setResizable(false);

        // 主容器
        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(BG_LIGHT);

        // 1. 中央骰子顯示區
        JPanel diceGrid = new JPanel(new GridLayout(2, 3, 15, 15));
        diceGrid.setOpaque(false);

        playerTitle.setFont(TITLE_FONT);
        playerTitle.setForeground(PLAYER_BLUE);
        dealerTitle.setFont(TITLE_FONT);
        dealerTitle.setForeground(DEALER_RED);

        diceGrid.add(playerTitle);
        diceGrid.add(pDie1);
        diceGrid.add(pDie2);

        diceGrid.add(dealerTitle);
        diceGrid.add(dDie1);
        diceGrid.add(dDie2);

        // 一打開就隨機產生骰子點數
        randomizeDice();

        // 2. 下方結果與控制區
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);

        resultLabel.setFont(RESULT_FONT);
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        resultLabel.setForeground(TEXT_DARK);

        statsLabel.setFont(STATS_FONT);
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsLabel.setForeground(TEXT_DARK);

        // 擲骰子按鈕
        rollButton.setFont(BUTTON_FONT);
        rollButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        rollButton.setMaximumSize(new Dimension(380, 40));
        rollButton.setFocusPainted(false);
        rollButton.addActionListener(e -> playRound());

        bottomPanel.add(resultLabel);
        bottomPanel.add(Box.createVerticalStrut(10));
        bottomPanel.add(statsLabel);
        bottomPanel.add(Box.createVerticalStrut(18));
        bottomPanel.add(rollButton);

        mainPanel.add(diceGrid, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    // 隨機產生四顆骰子的點數 (1~6)
    private void randomizeDice() {
        pDie1.setValue(random.nextInt(6) + 1);
        pDie2.setValue(random.nextInt(6) + 1);
        dDie1.setValue(random.nextInt(6) + 1);
        dDie2.setValue(random.nextInt(6) + 1);
    }

    // 執行一回合遊戲邏輯
    private void playRound() {
        // 直接呼叫 randomizeDice() 產生並設定四顆骰子的點數
        randomizeDice();

        // 從骰子元件取得點數
        int p1 = pDie1.getValue();
        int p2 = pDie2.getValue();
        int d1 = dDie1.getValue();
        int d2 = dDie2.getValue();

        int pSum = p1 + p2;
        int dSum = d1 + d2;

        // 判斷是否為豹子（兩顆骰子點數相同）
        boolean pPair = (p1 == p2);
        boolean dPair = (d1 == d2);

        // 依據豹子規則判定勝負
        if (pPair && !dPair) {
            wins++;
            resultLabel.setText(String.format("你贏了！(豹子 %d 勝 %d)", pSum, dSum));
            resultLabel.setForeground(PLAYER_BLUE);
        } else if (!pPair && dPair) {
            losses++;
            resultLabel.setText(String.format("你輸了！(%d 負 豹子 %d)", pSum, dSum));
            resultLabel.setForeground(DEALER_RED);
        } else if (pSum > dSum) {
            // 兩邊都是豹子，或兩邊都不是豹子，直接比較總點數
            wins++;
            String prefix = pPair ? "豹子" : "";
            resultLabel.setText(String.format("你贏了！ %s%d : %s%d", prefix, pSum, prefix, dSum));
            resultLabel.setForeground(PLAYER_BLUE);
        } else if (pSum < dSum) {
            losses++;
            String prefix = pPair ? "豹子" : "";
            resultLabel.setText(String.format("你輸了！ %s%d : %s%d", prefix, pSum, prefix, dSum));
            resultLabel.setForeground(DEALER_RED);
        } else {
            draws++;
            String prefix = pPair ? "豹子" : "";
            resultLabel.setText(String.format("平手！ %s%d : %s%d", prefix, pSum, prefix, dSum));
            resultLabel.setForeground(DRAW_GRAY);
        }

        // 更新戰績標籤
        statsLabel.setText(String.format("勝%d 敗%d 和%d", wins, losses, draws));
    }

    // 自訂繪製骰子的面板
    static class DicePanel extends JPanel {
        private int value = 1;
        private final Color color;

        public DicePanel(Color color) {
            this.color = color;
            setPreferredSize(new Dimension(100, 100));
            setOpaque(false);
        }

        public void setValue(int value) {
            this.value = value;
            repaint();
        }

        public int getValue() {
            return value;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 10;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            // 繪製白色圓角背景與彩色邊框
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, size, size, 22, 22);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(4f));
            g2.drawRoundRect(x, y, size, size, 22, 22);

            // 繪製點數
            int dotSize = size / 5;
            int left = x + size / 4;
            int center = x + size / 2;
            int right = x + size * 3 / 4;
            int top = y + size / 4;
            int middle = y + size / 2;
            int bottom = y + size * 3 / 4;

            if (value == 1 || value == 3 || value == 5) {
                drawDot(g2, center, middle, dotSize);
            }
            if (value >= 2) {
                drawDot(g2, left, top, dotSize);
                drawDot(g2, right, bottom, dotSize);
            }
            if (value >= 4) {
                drawDot(g2, right, top, dotSize);
                drawDot(g2, left, bottom, dotSize);
            }
            if (value == 6) {
                drawDot(g2, left, middle, dotSize);
                drawDot(g2, right, middle, dotSize);
            }
        }

        private void drawDot(Graphics2D g2, int cx, int cy, int d) {
            g2.fillOval(cx - d / 2, cy - d / 2, d, d);
        }
    }

    public static void main(String[] args) {
        // 確保在 Event Dispatch Thread 中啟動 Swing 介面
        SwingUtilities.invokeLater(() -> {
            new 延伸_2().setVisible(true);
        });
    }
}
import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class 延伸_1 extends JFrame {
    // 遊戲狀態變數
    private int chips = 100;       // 玩家起始 100 枚籌碼
    private int dealerChips = 100; // 莊家起始 100 枚籌碼
    private int wins = 0;
    private int losses = 0;
    private int draws = 0;
    private final Random random = new Random();

    // UI 元件
    private final DicePanel pDie1 = new DicePanel(new Color(26, 102, 204)); // 玩家藍色骰子
    private final DicePanel pDie2 = new DicePanel(new Color(26, 102, 204));
    private final DicePanel dDie1 = new DicePanel(new Color(214, 48, 49));  // 莊家紅色骰子
    private final DicePanel dDie2 = new DicePanel(new Color(214, 48, 49));

    private final JLabel playerTitle = new JLabel("玩家 (100)", SwingConstants.CENTER);
    private final JLabel dealerTitle = new JLabel("莊家 (100)", SwingConstants.CENTER);

    private final JLabel resultLabel = new JLabel("準備開始！請下注並擲骰子", SwingConstants.CENTER);
    private final JLabel statsLabel = new JLabel("勝0 敗0 和0", SwingConstants.CENTER);

    private final SpinnerNumberModel betModel = new SpinnerNumberModel(10, 1, 100, 10);
    private final JSpinner betSpinner = new JSpinner(betModel);
    private final JButton rollButton = new JButton("擲骰子");
    private final JButton restartButton = new JButton("重新開始");

    public 延伸_1() {
        setTitle("骰子對戰");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(null); // 視窗置中
        setResizable(false);

        // 主容器
        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(245, 246, 248));

        // 1. 中央骰子顯示區
        JPanel diceGrid = new JPanel(new GridLayout(2, 3, 15, 15));
        diceGrid.setOpaque(false);

        playerTitle.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
        playerTitle.setForeground(new Color(26, 102, 204));
        dealerTitle.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
        dealerTitle.setForeground(new Color(214, 48, 49));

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

        resultLabel.setFont(new Font("Microsoft JhengHei", Font.BOLD, 24));
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        resultLabel.setForeground(new Color(45, 52, 54));

        statsLabel.setFont(new Font("Microsoft JhengHei", Font.BOLD, 14));
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsLabel.setForeground(new Color(45, 52, 54));

        // 下注面板 (使用 JSpinner)
        JPanel betPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        betPanel.setOpaque(false);
        JLabel betLabel = new JLabel("下注金額：");
        betLabel.setFont(new Font("Microsoft JhengHei", Font.BOLD, 14));
        betSpinner.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 14));
        ((JSpinner.DefaultEditor) betSpinner.getEditor()).getTextField().setColumns(4);
        betPanel.add(betLabel);
        betPanel.add(betSpinner);

        // 擲骰子按鈕
        rollButton.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
        rollButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        rollButton.setMaximumSize(new Dimension(380, 40));
        rollButton.setFocusPainted(false);
        rollButton.addActionListener(e -> playRound());

        // 重新開始按鈕（平時隱藏，有人籌碼輸光時顯示）
        restartButton.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
        restartButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        restartButton.setMaximumSize(new Dimension(380, 40));
        restartButton.setFocusPainted(false);
        restartButton.setBackground(new Color(46, 204, 113));
        restartButton.setForeground(Color.WHITE);
        restartButton.setOpaque(true);
        restartButton.setBorderPainted(false);
        restartButton.setVisible(false);
        restartButton.addActionListener(e -> resetGame());

        bottomPanel.add(resultLabel);
        bottomPanel.add(Box.createVerticalStrut(8));
        bottomPanel.add(statsLabel);
        bottomPanel.add(Box.createVerticalStrut(10));
        bottomPanel.add(betPanel);
        bottomPanel.add(Box.createVerticalStrut(10));
        bottomPanel.add(rollButton);
        bottomPanel.add(Box.createVerticalStrut(8));
        bottomPanel.add(restartButton);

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
        int bet = (int) betSpinner.getValue();

        // 防呆：確保下注金額不超過雙方剩餘較少的籌碼
        int maxAllowed = Math.min(chips, dealerChips);
        if (bet > maxAllowed) {
            bet = maxAllowed;
            betSpinner.setValue(bet);
        }
        if (bet <= 0) {
            return;
        }

        // 隨機擲出雙方各兩顆骰子 (1~6)
        int p1 = random.nextInt(6) + 1;
        int p2 = random.nextInt(6) + 1;
        int d1 = random.nextInt(6) + 1;
        int d2 = random.nextInt(6) + 1;

        pDie1.setValue(p1);
        pDie2.setValue(p2);
        dDie1.setValue(d1);
        dDie2.setValue(d2);

        int pSum = p1 + p2;
        int dSum = d1 + d2;

        // 判定勝負與籌碼計算
        if (pSum > dSum) {
            wins++;
            chips += bet;
            dealerChips -= bet;
            resultLabel.setText(String.format("你贏了！ %d : %d", pSum, dSum));
            resultLabel.setForeground(new Color(26, 102, 204));
        } else if (pSum < dSum) {
            losses++;
            chips -= bet;
            dealerChips += bet;
            resultLabel.setText(String.format("你輸了！ %d : %d", pSum, dSum));
            resultLabel.setForeground(new Color(214, 48, 49));
        } else {
            draws++;
            resultLabel.setText(String.format("平手！ %d : %d", pSum, dSum));
            resultLabel.setForeground(new Color(99, 110, 114));
        }

        // 更新介面資訊（含雙方標籤旁邊的總籌碼）
        playerTitle.setText(String.format("玩家 (%d)", chips));
        dealerTitle.setText(String.format("莊家 (%d)", dealerChips));
        statsLabel.setText(String.format("勝%d 敗%d 和%d", wins, losses, draws));

        // 檢查是否有一方破產
        if (chips <= 0 || dealerChips <= 0) {
            rollButton.setEnabled(false);
            betSpinner.setEnabled(false);
            restartButton.setVisible(true); // 顯示重新開始按鈕

            String msg = (chips <= 0)
                ? "你的籌碼已全部輸光，遊戲結束！"
                : "莊家的籌碼已全部輸光，你贏得最終勝利！";
            JOptionPane.showMessageDialog(
                this,
                msg,
                "遊戲結束",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            // 動態調整 JSpinner 最大值為雙方剩餘較少的籌碼
            int nextMax = Math.min(chips, dealerChips);
            betModel.setMaximum(nextMax);
            if ((int) betSpinner.getValue() > nextMax) {
                betSpinner.setValue(nextMax);
            }
        }
    }

    // 重置遊戲狀態
    private void resetGame() {
        chips = 100;
        dealerChips = 100;
        wins = 0;
        losses = 0;
        draws = 0;

        playerTitle.setText("玩家 (100)");
        dealerTitle.setText("莊家 (100)");
        resultLabel.setText("準備開始！請下注並擲骰子");
        resultLabel.setForeground(new Color(45, 52, 54));
        statsLabel.setText("勝0 敗0 和0");

        // 重置時也隨機產生骰子點數
        randomizeDice();

        betModel.setMaximum(100);
        betSpinner.setValue(10);
        betSpinner.setEnabled(true);
        rollButton.setEnabled(true);
        restartButton.setVisible(false);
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
            new 延伸_1().setVisible(true);
        });
    }
}
// ------------------------------
// File: GamePanel.java (updated clamp camera bottom)
// ------------------------------
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

class GamePanel extends JPanel implements ActionListener {
    public static final int WIDTH = 960;
    public static final int HEIGHT = 540;
    private Image menuBg;
    private Image gameBg;
    private boolean downPressed = false;
    private boolean downLatch = false;

    private final Timer timer;

    private enum State { MENU, PLAYING, PAUSED, GAME_OVER }
    private State state = State.MENU;

    private final Level[] levels;
    private int currentLevelIndex = 0;

    private Player player;

    private final JButton startBtn;
    private final JButton restartBtn;
    private final JButton backToMenuBtn;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(120, 190, 255));
        setFocusable(true);
        setLayout(null);
        try {
            menuBg = new ImageIcon("menu_bg.png").getImage();
        } catch (Exception e) {
            menuBg = null;
        }
        try { 
            gameBg = new ImageIcon("game_bg.png").getImage(); 
        } catch (Exception e) { 
            gameBg = null; 
        }
        levels = new Level[] {
                LevelPresets.level1(),
                LevelPresets.level2(),
                LevelPresets.level3()
        };

        startBtn = new JButton("Start");
        startBtn.setFocusable(false);
        startBtn.setBounds(WIDTH/2 - 80, HEIGHT/2 - 20, 160, 40);
        startBtn.addActionListener(e -> startGame());
        add(startBtn);

        restartBtn = new JButton("Restart Level (R)");
        restartBtn.setFocusable(false);
        restartBtn.setBounds(WIDTH/2 - 120, HEIGHT/2 + 30, 240, 40);
        restartBtn.addActionListener(e -> { resetLevel(); setState(State.PLAYING); });
        add(restartBtn);
        restartBtn.setVisible(false);

        backToMenuBtn = new JButton("Back to Menu");
        backToMenuBtn.setFocusable(false);
        backToMenuBtn.setBounds(WIDTH/2 - 90, HEIGHT/2 + 80, 180, 40);
        backToMenuBtn.addActionListener(e -> goToMenu());
        add(backToMenuBtn);
        backToMenuBtn.setVisible(false);

        addKeyBindings();
        timer = new Timer(16, this);
        timer.start();
    }

    private void setState(State s) {
        state = s;
        startBtn.setVisible(state == State.MENU);
        boolean go = (state == State.GAME_OVER);
        restartBtn.setVisible(go);
        backToMenuBtn.setVisible(go);
        // ensure the panel regains focus and repaints when state changes
        if (state == State.PLAYING) requestFocusInWindow();
        // force layout update (helps on some LAFs)
        revalidate();
        repaint();
    }

    private void startGame() {
        loadLevel(0);
        currentLevelIndex = 0;
        setState(State.PLAYING);
        downLatch = false;
        // make sure keys work after clicking the button and UI refreshes now
        requestFocusInWindow();
        revalidate();
        repaint();
    }

    private void goToMenu() {
        setState(State.MENU);
        player = null;
        downLatch = false;
        repaint();
    }

    private void addKeyBindings() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        bind(im, am, "downPressed",  KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0, false), () -> { downPressed = true;  downLatch = true; });
        bind(im, am, "downReleased", KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0, true),  () -> { downPressed = false; });
        bind(im, am, "sPressed",     KeyStroke.getKeyStroke(KeyEvent.VK_S, 0, false),    () -> { downPressed = true;  downLatch = true; });
        bind(im, am, "sReleased",    KeyStroke.getKeyStroke(KeyEvent.VK_S, 0, true),     () -> { downPressed = false; });
        bind(im, am, "leftPressed", KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, false), () -> { if (state==State.PLAYING) player.left = true; });
        bind(im, am, "leftReleased", KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, true), () -> { if (player!=null) player.left = false; });
        bind(im, am, "rightPressed", KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, false), () -> { if (state==State.PLAYING) player.right = true; });
        bind(im, am, "rightReleased", KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, true), () -> { if (player!=null) player.right = false; });
        bind(im, am, "aPressed", KeyStroke.getKeyStroke(KeyEvent.VK_A, 0, false), () -> { if (state==State.PLAYING) player.left = true; });
        bind(im, am, "aReleased", KeyStroke.getKeyStroke(KeyEvent.VK_A, 0, true), () -> { if (player!=null) player.left = false; });
        bind(im, am, "dPressed", KeyStroke.getKeyStroke(KeyEvent.VK_D, 0, false), () -> { if (state==State.PLAYING) player.right = true; });
        bind(im, am, "dReleased", KeyStroke.getKeyStroke(KeyEvent.VK_D, 0, true), () -> { if (player!=null) player.right = false; });
        bind(im, am, "jump", KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, false), () -> { if (state==State.PLAYING) player.tryJump(); });
        bind(im, am, "reset", KeyStroke.getKeyStroke(KeyEvent.VK_R, 0, false), () -> {
            if (state==State.GAME_OVER || state==State.PLAYING) { resetLevel(); setState(State.PLAYING); }
        });
        bind(im, am, "pause", KeyStroke.getKeyStroke(KeyEvent.VK_P, 0, false), () -> {
            if (state==State.PLAYING) setState(State.PAUSED); else if (state==State.PAUSED) setState(State.PLAYING);
        });
        bind(im, am, "escape", KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false), this::goToMenu);
    }

    private void bind(InputMap im, ActionMap am, String name, KeyStroke ks, Runnable r) {
        im.put(ks, name);
        am.put(name, new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { r.run(); } });
    }

    private void loadLevel(int idx) {
        currentLevelIndex = idx;
        Level lvl = levels[currentLevelIndex];
        player = new Player(lvl.getSpawnX(), lvl.getSpawnY());
    }

    private void nextLevel() {
        int next = currentLevelIndex + 1;
        if (next >= levels.length) {
            JOptionPane.showMessageDialog(this, "Game Clear! 🎉");
            goToMenu();
            return;
        }
        loadLevel(next);
        downLatch = false; 
    }

    private void resetLevel() { loadLevel(currentLevelIndex); }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state != State.PLAYING) return;
        Level lvl = levels[currentLevelIndex];
        player.update(lvl);
        for (Enemy enemy : lvl.enemies) enemy.update(lvl);
        for (Enemy enemy : lvl.enemies) {
            if (!enemy.alive) continue;
            if (player.getBounds().intersects(enemy.getBounds())) {
                boolean stomp = (player.lastVy > 0) && (player.prevBottom() <= enemy.y + 2);

                if (stomp) {
                    enemy.hit(1);

                    // แยกผู้เล่นขึ้นไปเหนือหัวมอนกันค้างในฮิตบ็อกซ์
                    player.y = enemy.y - player.h - 1;
                    player.vy = -Player.BOUNCE_VELOCITY;
                    player.onGround = false;

                    // กันโดนสวนในเฟรมถัดไป
                    player.stompGrace = 8;
                    player.invincible = true;
                    player.invFrames = Math.max(player.invFrames, 8);

                    // โบนัส
                    player.score += 100;
                    if (!enemy.alive && player.hp < 3) player.hp++;

                } else {
                    if (player.stompGrace == 0 && !player.invincible) {
                        player.takeHit();
                    }   
                }
            }

        }
        lvl.enemies.removeIf(en -> !en.alive);
        lvl.coins.removeIf(c -> { if (player.getBounds().intersects(c.getBounds())) { player.score += 10; return true; } return false; });
        if (lvl.isOnTrap(player.getBounds())) player.takeHit();
        if (player.hp < 0) player.hp = 0;
        int killY = lvl.pixelHeight() + 2 * lvl.tileSize;
        if (player.y > killY) {
            player.hp = 0;
        }
        // ===== Goal check (use feet hitbox) =====
        Rectangle feet = new Rectangle(player.x, player.y + player.h - 2, player.w, 4);
        if (feet.intersects(lvl.flag)) {
            if (currentLevelIndex == 2) { // level 3: ต้องกดลง
                if (downPressed || downLatch) {
                    downLatch = false;   // consume latch
                    nextLevel();
                }
            } else {
                nextLevel(); // ด่าน 1-2 ชนแล้วผ่านเลย
            }
        }

        if (player.hp <= 0) { 
            player.hp = 0; 
            setState(State.GAME_OVER); 
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (state == State.MENU) {
            if (menuBg != null)
                g2.drawImage(menuBg, 0, 0, WIDTH, HEIGHT, null);
            else {
                g2.setColor(new Color(156, 210, 255));
                g2.fillRect(0, 0, WIDTH, HEIGHT);
            }
            g2.setColor(Color.white);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 48f));
            String title = "JUMP TO SURVIVE";
            int tw = g2.getFontMetrics().stringWidth(title);
            g2.drawString(title, (WIDTH - tw)/2, HEIGHT/2 - 80);
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 18f));
            String sub = "Use ←/→ or A/D to move, Space to jump";
            int sw = g2.getFontMetrics().stringWidth(sub);
            g2.drawString(sub, (WIDTH - sw)/2, HEIGHT/2 - 40);
            // draw a small hint if button overlapped
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14f));
            g2.drawString("Click Start to begin", (WIDTH - 160)/2, HEIGHT/2 + 5);
            return;
        }

        Level lvl = levels[currentLevelIndex];
        if (gameBg != null) 
            g2.drawImage(gameBg, 0, 0, WIDTH, HEIGHT, null);
        else { 
            g2.setColor(new Color(156,210,255)); 
            g2.fillRect(0,0,WIDTH,HEIGHT); 
        }
        int camX = Math.max(0, Math.min(player.x - WIDTH/2,  lvl.pixelWidth()  - WIDTH));
        int worldH = lvl.pixelHeight();                // ความสูงเวิลด์จริง (rows * tileSize)
        int yPad   = Math.max(0, HEIGHT - worldH);     // ถ้าเวิลด์เตี้ยกว่า ให้เลื่อนทั้งเวิลด์ลงมาติดขอบล่าง
        int maxCamY = Math.max(0, worldH - HEIGHT);    // ขอบล่างที่กล้องเลื่อนได้
        int camY    = Math.max(0, Math.min(player.y - HEIGHT / 2, maxCamY));
        // 🔁 translate: เอา yPad ชดเชยไว้ที่นี่
        g2.translate(-camX, -camY + yPad);

        lvl.draw(g2);
        for (Coin c : lvl.coins) c.draw(g2);
        for (Enemy enemy : lvl.enemies) enemy.draw(g2);
        player.draw(g2);

        g2.translate(camX, camY);
        g2.setColor(Color.white);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 16f));
        g2.drawString("Level: " + (currentLevelIndex+1) + "/" + levels.length, 12, 20);
        g2.drawString("Score: " + player.score, 12, 40);
        g2.drawString("HP: " + Math.max(0, player.hp), 12, 60);
        if (currentLevelIndex == 2) {
            Rectangle feet = new Rectangle(player.x, player.y + player.h - 2, player.w, 4);
            if (feet.intersects(lvl.flag)) {
                g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14f));
                g2.setColor(new Color(0, 0, 0, 170));
                g2.drawString("Press ↓ to enter the pipe", WIDTH/2 - 90, HEIGHT - 20);
            }
        }

        if (state == State.PAUSED) g2.drawString("PAUSED (P)", WIDTH/2 - 60, 20);
        if (state == State.GAME_OVER) {
            g2.setColor(new Color(0,0,0,150));
            g2.fillRect(0, 0, WIDTH, HEIGHT);
            g2.setColor(Color.WHITE);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 64f));
            String msg = "YOU DIED";
            int tw = g2.getFontMetrics().stringWidth(msg);
            g2.drawString(msg, (WIDTH - tw)/2, HEIGHT/2 - 40);
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 18f));
            String tip = "Press R to Restart or Back to Menu";
            int tw2 = g2.getFontMetrics().stringWidth(tip);
            g2.drawString(tip, (WIDTH - tw2)/2, HEIGHT/2 - 10);
        }
    }
}




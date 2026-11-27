
package com.duelx.game;

import com.duelx.network.GameClient;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class GamePanel extends JPanel {

    private final int WIDTH = 900;
    private final int HEIGHT = 600;

    private Paddle player1;
    private Paddle player2;
    private Ball ball;

    private int score1 = 0;
    private int score2 = 0;

    private int networkBallX = 443;
    private int networkBallY = 293;

    private boolean p1Up, p1Down;
    private boolean p2Up, p2Down;

    private final int playerId;
    private final GameClient client;
    private final boolean networkMode;

    private Timer gameTimer;

    // Elapsed game time
    private long gameStartTime;
    private long elapsedSeconds = 0;

    private final Color BACKGROUND = new Color(12, 15, 30);
    private final Color CYAN = new Color(0, 220, 255);
    private final Color PINK = new Color(255, 70, 160);

    public GamePanel() {
        this(0, null);
    }

    public GamePanel(int playerId, GameClient client) {

        this.playerId = playerId;
        this.client = client;
        this.networkMode = client != null;

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(BACKGROUND);
        setFocusable(true);

        player1 = new Paddle(35, 250, 14, 100, 7);
        player2 = new Paddle(850, 250, 14, 100, 7);

        ball = new Ball(443, 293, 14);

        setupKeyBindings();

        // Start elapsed timer
        gameStartTime = System.currentTimeMillis();

        gameTimer = new Timer(16, e -> {

            elapsedSeconds =
                    (System.currentTimeMillis() - gameStartTime) / 1000;

            if (!networkMode) {
                updateLocalGame();
            } else {
                repaint();
            }
        });

        gameTimer.start();

        if (networkMode) {
            client.setMessageListener(message ->
                SwingUtilities.invokeLater(() ->
                    handleNetworkMessage(message)
                )
            );
        }
    }

    private void setupKeyBindings() {

        if (!networkMode || playerId == 1) {

            bindKey("pressed W", "p1up",
                    () -> sendOrSet("UP", true, 1));

            bindKey("released W", "p1upRelease",
                    () -> sendOrSet("UP", false, 1));

            bindKey("pressed S", "p1down",
                    () -> sendOrSet("DOWN", true, 1));

            bindKey("released S", "p1downRelease",
                    () -> sendOrSet("DOWN", false, 1));
        }

        if (!networkMode || playerId == 2) {

            bindKey("pressed UP", "p2up",
                    () -> sendOrSet("UP", true, 2));

            bindKey("released UP", "p2upRelease",
                    () -> sendOrSet("UP", false, 2));

            bindKey("pressed DOWN", "p2down",
                    () -> sendOrSet("DOWN", true, 2));

            bindKey("released DOWN", "p2downRelease",
                    () -> sendOrSet("DOWN", false, 2));
        }
    }

    private void sendOrSet(
            String direction,
            boolean pressed,
            int player
    ) {

        if (networkMode) {

            client.sendInput(direction, pressed);

        } else {

            if (player == 1 && direction.equals("UP")) {
                p1Up = pressed;
            }

            if (player == 1 && direction.equals("DOWN")) {
                p1Down = pressed;
            }

            if (player == 2 && direction.equals("UP")) {
                p2Up = pressed;
            }

            if (player == 2 && direction.equals("DOWN")) {
                p2Down = pressed;
            }
        }
    }

    private void bindKey(
            String key,
            String name,
            Runnable action
    ) {

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key), name);

        getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void updateLocalGame() {

        if (p1Up) player1.moveUp();
        if (p1Down) player1.moveDown(HEIGHT);

        if (p2Up) player2.moveUp();
        if (p2Down) player2.moveDown(HEIGHT);

        ball.move();

        if (ball.getY() <= 0 ||
                ball.getY() + ball.getSize() >= HEIGHT) {
            ball.bounceVertical();
        }

        if (ball.getDX() < 0 &&
                ball.getBounds().intersects(player1.getBounds())) {
            ball.bounceHorizontal();
        }

        if (ball.getDX() > 0 &&
                ball.getBounds().intersects(player2.getBounds())) {
            ball.bounceHorizontal();
        }

        if (ball.getX() > WIDTH) {
            score1++;
            resetLocalBall(1);
        }

        if (ball.getX() + ball.getSize() < 0) {
            score2++;
            resetLocalBall(-1);
        }

        repaint();
    }

    private void resetLocalBall(int direction) {

        ball.reset(
                WIDTH / 2 - 7,
                HEIGHT / 2 - 7,
                direction
        );
    }

    public void handleNetworkMessage(String message) {

        if (!message.startsWith("STATE ")) {
            return;
        }

        try {

            String[] data = message.split(" ");

            if (data.length != 7) {
                return;
            }

            int p1 = Integer.parseInt(data[1]);
            int p2 = Integer.parseInt(data[2]);

            networkBallX = Integer.parseInt(data[3]);
            networkBallY = Integer.parseInt(data[4]);

            score1 = Integer.parseInt(data[5]);
            score2 = Integer.parseInt(data[6]);

            player1.setY(p1);
            player2.setY(p2);

            repaint();

        } catch (NumberFormatException e) {
            System.out.println("Invalid game state received.");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Center divider
        g2.setColor(new Color(65, 75, 105));

        g2.setStroke(new BasicStroke(
                3,
                BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_ROUND,
                0,
                new float[]{10, 12},
                0
        ));

        g2.drawLine(WIDTH / 2, 0, WIDTH / 2, HEIGHT);

        // Player 1 paddle
        g2.setColor(CYAN);

        g2.fillRoundRect(
                player1.getX(),
                player1.getY(),
                player1.getWidth(),
                player1.getHeight(),
                10, 10
        );

        // Player 2 paddle
        g2.setColor(PINK);

        g2.fillRoundRect(
                player2.getX(),
                player2.getY(),
                player2.getWidth(),
                player2.getHeight(),
                10, 10
        );

        // Ball
        g2.setColor(Color.WHITE);

        int drawBallX = networkMode
                ? networkBallX : ball.getX();

        int drawBallY = networkMode
                ? networkBallY : ball.getY();

        g2.fillOval(
                drawBallX,
                drawBallY,
                ball.getSize(),
                ball.getSize()
        );

        // Scoreboard
        g2.setFont(new Font("Arial", Font.BOLD, 48));

        g2.setColor(CYAN);
        g2.drawString(String.valueOf(score1), 390, 65);

        g2.setColor(PINK);
        g2.drawString(String.valueOf(score2), 485, 65);

        // Elapsed timer
        long minutes = elapsedSeconds / 60;
        long seconds = elapsedSeconds % 60;

        String timeText = String.format(
                "%02d:%02d", minutes, seconds
        );

        g2.setFont(new Font("Arial", Font.BOLD, 25));
        g2.setColor(Color.WHITE);

        FontMetrics fm = g2.getFontMetrics();

        int timerX = (WIDTH - fm.stringWidth(timeText)) / 2;

        g2.drawString(timeText, timerX, 110);

        // Player labels
        g2.setFont(new Font("Arial", Font.BOLD, 14));

        g2.setColor(CYAN);
        g2.drawString("PLAYER 1", 30, 30);

        g2.setColor(PINK);
        g2.drawString("PLAYER 2", 790, 30);

        g2.dispose();
    }

    public void stopGame() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
    }
}

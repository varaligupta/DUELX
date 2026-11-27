
package com.duelx.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.net.URL;

import com.duelx.network.GameServer;
import com.duelx.network.GameClient;

public class WelcomeFrame extends JFrame {

    private final Color BACKGROUND = new Color(12, 15, 30);
    private final Color ACCENT = new Color(0, 220, 255);
    private final Color TEXT = new Color(240, 245, 255);

    private GameServer server;
    private GameClient client;

    private JButton hostButton;
    private JButton joinButton;
    private JLabel statusLabel;

    private int playerId = 0;
    private boolean gameLaunched = false;
    private boolean transferred = false;

    public WelcomeFrame() {

        setTitle("DUELX - Multiplayer Pong Arena");

        // Application window icon
        URL iconURL = getClass().getResource("/images/duelx-icon.png");

        if (iconURL != null) {
            setIconImage(new ImageIcon(iconURL).getImage());
        } else {
            System.out.println("DUELX application icon not found!");
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(40, 100, 30, 100)
        );

        // Main DUELX graphical logo
        URL logoURL = getClass().getResource("/images/duelx-logo.png");

        if (logoURL != null) {

            ImageIcon originalLogo = new ImageIcon(logoURL);

            Image scaledLogo = originalLogo.getImage().getScaledInstance(
                    520, 169, Image.SCALE_SMOOTH
            );

            JLabel logo = new JLabel(new ImageIcon(scaledLogo));
            logo.setAlignmentX(Component.CENTER_ALIGNMENT);
            logo.setHorizontalAlignment(SwingConstants.CENTER);

            mainPanel.add(logo);

        } else {

            System.out.println("DUELX logo not found!");

            JLabel logo = new JLabel("DUELX");
            logo.setFont(new Font("Arial", Font.BOLD, 64));
            logo.setForeground(ACCENT);
            logo.setAlignmentX(Component.CENTER_ALIGNMENT);

            mainPanel.add(logo);
        }

        JLabel subtitle = new JLabel("MULTIPLAYER PONG ARENA");
        subtitle.setFont(new Font("Arial", Font.BOLD, 16));
        subtitle.setForeground(TEXT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel(
                "ONE BALL. TWO PLAYERS. ONE WINNER."
        );

        tagline.setFont(new Font("Arial", Font.PLAIN, 13));
        tagline.setForeground(Color.LIGHT_GRAY);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(subtitle);
        mainPanel.add(Box.createVerticalStrut(12));
        mainPanel.add(tagline);
        mainPanel.add(Box.createVerticalStrut(30));

        JButton playButton = createButton("PLAY MULTIPLAYER");
        hostButton = createButton("HOST GAME");
        joinButton = createButton("JOIN GAME");
        JButton exitButton = createButton("EXIT");

        mainPanel.add(playButton);
        mainPanel.add(Box.createVerticalStrut(12));
        mainPanel.add(hostButton);
        mainPanel.add(Box.createVerticalStrut(12));
        mainPanel.add(joinButton);
        mainPanel.add(Box.createVerticalStrut(12));
        mainPanel.add(exitButton);

        mainPanel.add(Box.createVerticalStrut(18));

        statusLabel = new JLabel("Ready to play");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        statusLabel.setForeground(Color.LIGHT_GRAY);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(statusLabel);

        playButton.addActionListener(e -> {

            GameFrame game = new GameFrame();
            game.setVisible(true);
            dispose();
        });

        hostButton.addActionListener(e -> hostGame());

        joinButton.addActionListener(e -> joinGame());

        exitButton.addActionListener(e -> {
            cleanup();
            dispose();
        });

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                cleanup();
            }
        });

        add(mainPanel);
    }

    private void hostGame() {

        hostButton.setEnabled(false);
        joinButton.setEnabled(false);

        statusLabel.setText("Starting DUELX server...");

        try {

            server = new GameServer();
            server.startServer();

            statusLabel.setText(
                    "Server started. Connecting as Player 1..."
            );

            connectToServer("localhost");

        } catch (IOException e) {

            hostButton.setEnabled(true);
            joinButton.setEnabled(true);

            statusLabel.setText("Could not start server.");

            showMessage(
                    "Unable to start server.\n\n" +
                    e.getMessage()
            );
        }
    }

    private void joinGame() {

        String hostAddress = JOptionPane.showInputDialog(
                this,
                "Enter the host's IP address:",
                "Join DUELX Game",
                JOptionPane.QUESTION_MESSAGE
        );

        if (hostAddress == null ||
                hostAddress.trim().isEmpty()) {
            return;
        }

        hostButton.setEnabled(false);
        joinButton.setEnabled(false);

        statusLabel.setText("Connecting to host...");

        connectToServer(hostAddress.trim());
    }

    private void connectToServer(String hostAddress) {

        final String address = hostAddress;

        SwingWorker<Void, Void> worker =
                new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {

                client = new GameClient();

                client.connect(address, message ->
                        SwingUtilities.invokeLater(() ->
                                handleServerMessage(message)
                        )
                );

                return null;
            }

            @Override
            protected void done() {

                try {

                    get();

                    statusLabel.setText(
                            "Connected. Waiting for opponent..."
                    );

                } catch (Exception e) {

                    hostButton.setEnabled(true);
                    joinButton.setEnabled(true);

                    statusLabel.setText("Connection failed.");

                    if (client != null) {
                        client.disconnect();
                        client = null;
                    }

                    if (server != null) {
                        server.stopServer();
                        server = null;
                    }

                    showMessage(
                            "Could not connect to " + address +
                            ".\n\nCheck the IP address and server."
                    );
                }
            }
        };

        worker.execute();
    }

    private void handleServerMessage(String message) {

        if (message.startsWith("WELCOME ")) {

            playerId = Integer.parseInt(
                    message.substring("WELCOME ".length())
            );

            statusLabel.setText(
                    "Connected as Player " + playerId
            );

        } else if (message.startsWith("STATUS ")) {

            int count = Integer.parseInt(
                    message.substring("STATUS ".length())
            );

            if (count == 1) {

                statusLabel.setText(
                        "1/2 players connected. Waiting for opponent..."
                );

            } else if (count == 2) {

                statusLabel.setText(
                        "Both players connected! Starting game..."
                );

                launchMultiplayerGame();
            }

        } else if (message.equals("DISCONNECTED")) {

            statusLabel.setText("Disconnected from server.");

            if (!gameLaunched) {
                showMessage("Connection to server was lost.");
                hostButton.setEnabled(true);
                joinButton.setEnabled(true);
            }
        }
    }

    private void launchMultiplayerGame() {

        if (gameLaunched || playerId == 0 || client == null) {
            return;
        }

        gameLaunched = true;
        transferred = true;

        GameFrame game = new GameFrame(
                client,
                playerId,
                server
        );

        game.setVisible(true);
        dispose();
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setForeground(TEXT);
        button.setBackground(new Color(30, 38, 65));
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createLineBorder(ACCENT, 1)
        );

        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setMaximumSize(new Dimension(300, 48));
        button.setPreferredSize(new Dimension(300, 48));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "DUELX",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void cleanup() {

        if (transferred) {
            return;
        }

        if (client != null) {
            client.disconnect();
            client = null;
        }

        if (server != null) {
            server.stopServer();
            server = null;
        }
    }
}

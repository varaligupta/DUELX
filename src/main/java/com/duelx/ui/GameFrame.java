
package com.duelx.ui;

import com.duelx.game.GamePanel;
import com.duelx.network.GameClient;
import com.duelx.network.GameServer;

import javax.swing.*;
import java.awt.*;

public class GameFrame extends JFrame {

    private GamePanel gamePanel;

    private GameClient client;
    private GameServer server;

    public GameFrame() {

        this(null, 0, null);
    }

    public GameFrame(
            GameClient client,
            int playerId,
            GameServer server
    ) {

        this.client = client;
        this.server = server;

        setTitle("DUELX - Pong Arena");

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        if (client == null) {
            gamePanel = new GamePanel();
        } else {
            gamePanel = new GamePanel(playerId, client);
        }

        add(gamePanel, BorderLayout.CENTER);

        pack();

        setLocationRelativeTo(null);

        setResizable(false);
    }

    @Override
    public void dispose() {

        if (gamePanel != null) {
            gamePanel.stopGame();
        }

        if (client != null) {
            client.disconnect();
            client = null;
        }

        if (server != null) {
            server.stopServer();
            server = null;
        }

        super.dispose();
    }
}


package com.duelx.network;

import java.io.*;
import java.net.*;
import java.util.*;

public class GameServer {

    private static final int PORT = 5000;
    private static final int WIDTH = 900;
    private static final int HEIGHT = 600;

    private ServerSocket serverSocket;
    private final List<ClientHandler> players = new ArrayList<>();

    private volatile boolean running = false;
    private int nextPlayerId = 1;

    private int p1Y = 250;
    private int p2Y = 250;

    private int ballX = 443;
    private int ballY = 293;
    private int ballDX = 5;
    private int ballDY = 4;

    private int score1 = 0;
    private int score2 = 0;

    public void startServer() throws IOException {

        serverSocket = new ServerSocket(PORT);
        running = true;

        System.out.println("DUELX Server started on port " + PORT);

        Thread acceptThread = new Thread(() -> {
            while (running) {
                try {
                    Socket socket = serverSocket.accept();
                    addPlayer(socket);
                } catch (IOException e) {
                    if (running) {
                        System.out.println("Server error: " + e.getMessage());
                    }
                }
            }
        });

        acceptThread.setDaemon(true);
        acceptThread.start();

        Thread gameThread = new Thread(() -> {
            while (running) {
                if (getPlayerCount() == 2) {
                    updateGame();
                    broadcastState();
                }

                try {
                    Thread.sleep(16);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        gameThread.setDaemon(true);
        gameThread.start();
    }

    private synchronized void addPlayer(Socket socket)
            throws IOException {

        if (players.size() >= 2) {
            socket.close();
            return;
        }

        int id = nextPlayerId++;

        ClientHandler player = new ClientHandler(socket, id);
        players.add(player);

        player.sendMessage("WELCOME " + id);

        System.out.println("Player " + id + " connected.");

        broadcastStatus();
        player.start();
    }

    private synchronized int getPlayerCount() {
        return players.size();
    }

    private synchronized void broadcastStatus() {

        String message = "STATUS " + players.size();

        for (ClientHandler player : players) {
            player.sendMessage(message);
        }

        if (players.size() == 2) {
            System.out.println("Both players connected. Game started!");
        }
    }

    private synchronized void updateGame() {

        for (ClientHandler player : players) {

            if (player.playerId == 1) {
                if (player.up) p1Y -= 7;
                if (player.down) p1Y += 7;
            }

            if (player.playerId == 2) {
                if (player.up) p2Y -= 7;
                if (player.down) p2Y += 7;
            }
        }

        p1Y = Math.max(0, Math.min(HEIGHT - 100, p1Y));
        p2Y = Math.max(0, Math.min(HEIGHT - 100, p2Y));

        ballX += ballDX;
        ballY += ballDY;

        // Wall collision
        if (ballY <= 0 || ballY + 14 >= HEIGHT) {
            ballDY = -ballDY;
        }

        // Player 1 collision
        if (ballDX < 0 &&
                ballX <= 49 &&
                ballX + 14 >= 35 &&
                ballY + 14 >= p1Y &&
                ballY <= p1Y + 100) {

            ballDX = -ballDX;
            ballX = 49;
        }

        // Player 2 collision
        if (ballDX > 0 &&
                ballX + 14 >= 850 &&
                ballX <= 864 &&
                ballY + 14 >= p2Y &&
                ballY <= p2Y + 100) {

            ballDX = -ballDX;
            ballX = 836;
        }

        // Player 1 scores
        if (ballX > WIDTH) {
            score1++;
            resetBall(1);
        }

        // Player 2 scores
        if (ballX + 14 < 0) {
            score2++;
            resetBall(-1);
        }
    }

    private void resetBall(int direction) {

        ballX = WIDTH / 2 - 7;
        ballY = HEIGHT / 2 - 7;

        ballDX = 5 * direction;
        ballDY = 4;
    }

    private synchronized void broadcastState() {

        String state = "STATE " +
                p1Y + " " +
                p2Y + " " +
                ballX + " " +
                ballY + " " +
                score1 + " " +
                score2;

        for (ClientHandler player : players) {
            player.sendMessage(state);
        }
    }

    private synchronized void removePlayer(ClientHandler player) {

        if (players.remove(player)) {
            System.out.println(
                    "Player " + player.playerId + " disconnected."
            );

            broadcastStatus();
        }
    }

    public void stopServer() {

        running = false;

        synchronized (this) {
            for (ClientHandler player : players) {
                player.closeConnection();
            }

            players.clear();
        }

        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }

        System.out.println("DUELX Server stopped.");
    }

    private class ClientHandler implements Runnable {

        private final Socket socket;
        private final int playerId;

        private PrintWriter output;
        private BufferedReader input;

        private volatile boolean up = false;
        private volatile boolean down = false;

        ClientHandler(Socket socket, int playerId)
                throws IOException {

            this.socket = socket;
            this.playerId = playerId;

            input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            output = new PrintWriter(
                    socket.getOutputStream(), true
            );
        }

        void start() {
            Thread thread = new Thread(this);
            thread.setDaemon(true);
            thread.start();
        }

        synchronized void sendMessage(String message) {
            if (output != null) {
                output.println(message);
            }
        }

        @Override
        public void run() {

            try {
                String message;

                while ((message = input.readLine()) != null) {

                    String[] parts = message.split(" ");

                    if (parts.length == 3 &&
                            parts[0].equals("INPUT")) {

                        boolean pressed = parts[2].equals("1");

                        if (parts[1].equals("UP")) {
                            up = pressed;
                        }

                        if (parts[1].equals("DOWN")) {
                            down = pressed;
                        }
                    }
                }

            } catch (IOException e) {
                System.out.println(
                        "Player " + playerId + " connection lost."
                );

            } finally {
                removePlayer(this);
                closeConnection();
            }
        }

        void closeConnection() {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}

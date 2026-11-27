
package com.duelx.network;

import java.io.*;
import java.net.*;

public class GameClient {

    public interface MessageListener {
        void onMessage(String message);
    }

    private Socket socket;
    private PrintWriter output;
    private BufferedReader input;

    private volatile MessageListener listener;

    public void connect(
            String host,
            MessageListener listener
    ) throws IOException {

        this.listener = listener;

        socket = new Socket();

        socket.connect(
                new InetSocketAddress(host, 5000),
                4000
        );

        input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );

        output = new PrintWriter(
                socket.getOutputStream(), true
        );

        Thread receiver = new Thread(() -> {

            try {
                String message;

                while ((message = input.readLine()) != null) {

                    MessageListener current = this.listener;

                    if (current != null) {
                        current.onMessage(message);
                    }
                }

            } catch (IOException ignored) {
            } finally {
                MessageListener current = this.listener;

                if (current != null) {
                    current.onMessage("DISCONNECTED");
                }
            }
        });

        receiver.setDaemon(true);
        receiver.start();
    }

    public void setMessageListener(MessageListener listener) {
        this.listener = listener;
    }

    public synchronized void sendMessage(String message) {

        if (output != null && !socket.isClosed()) {
            output.println(message);
        }
    }

    public void sendInput(String direction, boolean pressed) {
        sendMessage(
                "INPUT " + direction + " " +
                (pressed ? "1" : "0")
        );
    }

    public void disconnect() {

        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }
}

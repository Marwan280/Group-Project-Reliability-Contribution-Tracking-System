package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private static final int PORT = 12345; // Server port
    private static final int MAX_CLIENTS = 50; // Maximum number of concurrent clients
    private ServerSocket serverSocket;
    private ExecutorService clientThreadPool;

    public Server() {
        try {
            serverSocket = new ServerSocket(PORT);
            clientThreadPool = Executors.newFixedThreadPool(MAX_CLIENTS);
            System.out.println("Server started on port " + PORT);
        } catch (IOException e) {
            System.err.println("Error starting server: " + e.getMessage());
            System.exit(1);
        }
    }

    public void start() {
        System.out.println("Waiting for clients to connect...");
        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress());
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clientThreadPool.execute(clientHandler);
            } catch (IOException e) {
                System.err.println("Error accepting client connection: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        Server server = new Server();
        server.start();
    }
}
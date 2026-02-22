package org.example;

import java.io.*;
import java.net.*;
import java.util.*;

public class server {

    private static List<ClientHandler> clients = new ArrayList<>();
    private static int clientCount = 0;

    public static void main(String[] args) throws Exception{
        ServerSocket server = new ServerSocket(5000);
        System.out.println("Server Started..... Waiting for clients...");

        while (true) {
            Socket socket = server.accept();
            clientCount++;
            int clientId = clientCount;
            System.out.println("Client " + clientId + " Connected!");

            ClientHandler clientHandler = new ClientHandler(socket, clientId);
            clients.add(clientHandler);
            clientHandler.start();
        }
    }

    static class ClientHandler extends Thread {
        Socket socket;
        int clientId;
        PrintWriter output;

        ClientHandler(Socket socket, int clientId) {
            this.socket = socket;
            this.clientId = clientId;
        }

        public void run() {
            try {
                output = new PrintWriter(socket.getOutputStream(), true);
                output.println("ID:" + clientId);
                
                BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String msg;

                while ((msg = input.readLine()) != null) {
                    System.out.println("Client " + clientId + ": " + msg);
                    broadcast(clientId + ":" + msg, clientId);
                }
            } catch (Exception e) {
                System.out.println("Client " + clientId + " disconnected");
            }
        }
    }

    private static void broadcast(String message, int senderId) {
        for (ClientHandler client : clients) {
            if (client.clientId != senderId) {
                client.output.println(message);
            }
        }
    }
}

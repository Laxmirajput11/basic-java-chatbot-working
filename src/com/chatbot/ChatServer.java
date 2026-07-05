package com.chatbot;

import com.sun.net.httpserver.*;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class ChatServer {

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/chat", new ChatHandler());
        server.setExecutor(null);
        server.start();

        System.out.println("Chatbot running at http://localhost:8080/chat");
    }

    static class ChatHandler implements HttpHandler {

        private final ChatLogic logic = new ChatLogic();

        @Override
        public void handle(HttpExchange exchange) throws IOException {

            try {
                
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

                if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }

                if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }

                String userMessage = new String(
                        exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8
                ).trim();

                if (userMessage.isEmpty()) {
                    userMessage = "empty message";
                }

                String reply = logic.getReply(userMessage);

                // save chat
                logic.saveChat(userMessage, reply);

                byte[] response = reply.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add(
                        "Content-Type", "text/plain; charset=UTF-8"
                );
                exchange.sendResponseHeaders(200, response.length);

                OutputStream os = exchange.getResponseBody();
                os.write(response);
                os.close();

            } catch (Exception e) {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
            }
        }
    }
}

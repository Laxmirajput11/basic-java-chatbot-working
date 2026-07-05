package com.chatbot;

import com.mongodb.client.*;
import org.bson.Document;

import java.util.List;

public class MongoService {

    private final MongoCollection<Document> qaCollection;
    private final MongoCollection<Document> chatCollection;

    public MongoService() {
        MongoClient client = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = client.getDatabase("chatbotDB");

        qaCollection = db.getCollection("qa");
        chatCollection = db.getCollection("chats");
    }

    // Fetch answer from QA collection
    public String findAnswer(String userMessage) {

        String msg = userMessage.toLowerCase();

        for (Document doc : qaCollection.find()) {

            if (!doc.containsKey("keywords") || !doc.containsKey("answer")) {
                continue;
            }

            @SuppressWarnings("unchecked")
            List<String> keywords = (List<String>) doc.get("keywords");

            if (keywords == null) continue;

            for (String key : keywords) {
                if (msg.contains(key.toLowerCase())) {
                    return doc.getString("answer");
                }
            }
        }

        return null; 
    }

    // Saving history
    public void saveChat(String user, String bot) {
        Document doc = new Document("user", user)
                .append("bot", bot)
                .append("timestamp", System.currentTimeMillis());

        chatCollection.insertOne(doc);
    }
}

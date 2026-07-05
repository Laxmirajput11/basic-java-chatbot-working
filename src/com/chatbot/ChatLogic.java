package com.chatbot;

public class ChatLogic {

    private final MongoService mongo = new MongoService();

    public String getReply(String userMessage) {

        String answer = mongo.findAnswer(userMessage);

        if (answer == null || answer.isEmpty()) {
            return "Sorry, I don't know the answer to that yet.";
        }

        return answer;
    }

    public void saveChat(String user, String bot) {
        mongo.saveChat(user, bot);
    }
}

function sendMessage() {
    const input = document.getElementById("userInput");
    const message = input.value.trim();
    if (message === "") return;

    const chatBox = document.getElementById("chatBox");

    // Show user message
    const userDiv = document.createElement("div");
    userDiv.className = "user-msg";
    userDiv.innerText = message;
    chatBox.appendChild(userDiv);

    input.value = "";
    chatBox.scrollTop = chatBox.scrollHeight;

    // Send message to Java backend
    fetch("http://localhost:8080/chat", {
        method: "POST",
        headers: {
            "Content-Type": "text/plain"
        },
        body: message
    })
    .then(response => response.text())
    .then(reply => {
        const botDiv = document.createElement("div");
        botDiv.className = "bot-msg";
        botDiv.innerText = reply;
        chatBox.appendChild(botDiv);
        chatBox.scrollTop = chatBox.scrollHeight;
    })
    .catch(error => {
        const botDiv = document.createElement("div");
        botDiv.className = "bot-msg";
        botDiv.innerText = "Server not reachable.";
        chatBox.appendChild(botDiv);
    });
}

// Enter key support
document.getElementById("userInput").addEventListener("keypress", function (e) {
    if (e.key === "Enter") {
        sendMessage();
    }
});

let stompClient = null;

function connectLiveLogs() {

    const logContainer = document.getElementById("liveConsole");

    if (!logContainer) {
        console.error("liveConsole element not found in HTML");
        return;
    }

    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);

    stompClient.connect({}, function () {

        stompClient.subscribe('/topic/logs', function (message) {

            const line = document.createElement("div");
            line.textContent = message.body;
            line.style.color = "#00ff00";

            logContainer.appendChild(line);
            logContainer.scrollTop = logContainer.scrollHeight;
        });

    });
}

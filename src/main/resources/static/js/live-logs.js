let stompClient = null;

function connectLiveLogs() {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);

    stompClient.connect({}, function () {

        console.log("Live log socket connected");

        // ✅ PROGRESS
        stompClient.subscribe('/topic/progress', function (message) {
            const percent = message.body;
            document.getElementById("progressBar").style.width = percent + "%";
            document.getElementById("progressText").innerText = percent + "%";
        });

        // ✅ LIVE LOGS (THIS WAS MISSING)
        stompClient.subscribe('/topic/logs', function (message) {
            const consoleBox = document.getElementById("liveConsole");
            consoleBox.innerText += message.body + "\n";
            consoleBox.scrollTop = consoleBox.scrollHeight;
        });

    });
}

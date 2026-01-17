var socket = new SockJS('/ws');
var stomp = Stomp.over(socket);

stomp.connect({}, function () {
    stomp.subscribe('/topic/progress', function (msg) {
        document.getElementById("progress").style.width = msg.body + "%";
        document.getElementById("progressText").innerText = msg.body + "%";
    });
});

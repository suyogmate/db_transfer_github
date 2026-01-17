package db_transfer.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class LiveLogService {

    private final SimpMessagingTemplate messagingTemplate;

    public LiveLogService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void send(String message) {
    	messagingTemplate.convertAndSend("/topic/logs", message);
    }
}
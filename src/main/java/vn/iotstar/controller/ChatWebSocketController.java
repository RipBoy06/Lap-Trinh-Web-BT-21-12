package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import vn.iotstar.dto.TypingEvent;
import vn.iotstar.entity.ChatMessage;
import vn.iotstar.service.ChatService;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat/{roomId}")
    public void sendMessage(@DestinationVariable String roomId, @Payload ChatMessage message) {
        message.setRoomId(roomId);
        chatService.saveAndBroadcastMessage(message);
    }

    @MessageMapping("/typing/{roomId}")
    public void sendTyping(@DestinationVariable String roomId, @Payload TypingEvent event) {
        event.setRoomId(roomId);
        messagingTemplate.convertAndSend("/topic/room/" + roomId + "/typing", event);
    }
}

package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.iotstar.dto.CreateRoomRequest;
import vn.iotstar.entity.ChatMessage;
import vn.iotstar.entity.ChatRoom;
import vn.iotstar.service.ChatService;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class ChatRestController {

    private final ChatService chatService;

    @GetMapping
    public List<ChatRoom> getAllRooms() {
        return chatService.getAllRooms();
    }

    @PostMapping
    public ResponseEntity<ChatRoom> createRoom(@RequestBody CreateRoomRequest request) {
        return ResponseEntity.ok(chatService.createRoom(request.getCustomerName(), request.getTopic()));
    }

    @GetMapping("/{roomId}/messages")
    public List<ChatMessage> getMessages(@PathVariable String roomId) {
        return chatService.getMessagesByRoom(roomId);
    }

    @PostMapping("/{roomId}/read")
    public ResponseEntity<ChatRoom> markAsRead(@PathVariable String roomId) {
        return ResponseEntity.ok(chatService.markAsRead(roomId));
    }

    @PostMapping("/{roomId}/request-agent")
    public ResponseEntity<ChatRoom> requestAgent(@PathVariable String roomId) {
        return ResponseEntity.ok(chatService.requestHumanAgent(roomId));
    }

    @PostMapping("/{roomId}/takeover")
    public ResponseEntity<ChatRoom> takeover(@PathVariable String roomId) {
        return ResponseEntity.ok(chatService.agentTakeover(roomId));
    }

    @PostMapping("/{roomId}/return-bot")
    public ResponseEntity<ChatRoom> returnToBot(@PathVariable String roomId) {
        return ResponseEntity.ok(chatService.returnToBot(roomId));
    }

    @PostMapping("/{roomId}/close")
    public ResponseEntity<ChatRoom> closeRoom(@PathVariable String roomId) {
        return ResponseEntity.ok(chatService.closeRoom(roomId));
    }
}

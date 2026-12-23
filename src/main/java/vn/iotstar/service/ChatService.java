package vn.iotstar.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.ChatMessage;
import vn.iotstar.entity.ChatRoom;
import vn.iotstar.repository.ChatMessageRepository;
import vn.iotstar.repository.ChatRoomRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRoomRepository roomRepository;
    private final ChatMessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public List<ChatRoom> getAllRooms() {
        return roomRepository.findAllByOrderByUpdatedAtDesc();
    }

    public List<ChatMessage> getMessagesByRoom(String roomId) {
        return messageRepository.findByRoomIdOrderByTimestampAsc(roomId);
    }

    @Transactional
    public ChatRoom createRoom(String customerName, String topic) {
        String cleanName = (customerName == null || customerName.isBlank())
                ? "Khách hàng"
                : customerName.trim();
        String cleanTopic = (topic == null || topic.isBlank())
                ? "Hỗ trợ chung"
                : topic.trim();

        String roomId = "RM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        ChatRoom room = ChatRoom.builder()
                .id(roomId)
                .customerName(cleanName)
                .topic(cleanTopic)
                .status("OPEN")
                .lastMessage("Phiên hỗ trợ đã được khởi tạo")
                .unreadCount(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        room = roomRepository.save(room);

        ChatMessage welcome = ChatMessage.builder()
                .roomId(roomId)
                .sender("Hệ thống")
                .senderRole("SYSTEM")
                .type("SYSTEM")
                .content("Chào " + cleanName + "! Nhân viên hỗ trợ sẽ phản hồi bạn trong giây lát.")
                .timestamp(LocalDateTime.now())
                .build();
        messageRepository.save(welcome);

        // Notify all connected agents about the new support room
        messagingTemplate.convertAndSend("/topic/rooms", room);
        return room;
    }

    @Transactional
    public ChatMessage saveAndBroadcastMessage(ChatMessage incoming) {
        ChatRoom room = roomRepository.findById(incoming.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phòng chat: " + incoming.getRoomId()));

        if ("CLOSED".equalsIgnoreCase(room.getStatus())) {
            throw new IllegalStateException("Phiên chat đã đóng.");
        }

        incoming.setTimestamp(LocalDateTime.now());
        if (incoming.getType() == null || incoming.getType().isBlank()) {
            incoming.setType("CHAT");
        }
        ChatMessage saved = messageRepository.save(incoming);

        room.setLastMessage(saved.getContent());
        room.setUpdatedAt(LocalDateTime.now());
        if ("CUSTOMER".equalsIgnoreCase(saved.getSenderRole())) {
            room.setUnreadCount(room.getUnreadCount() + 1);
        } else if ("AGENT".equalsIgnoreCase(saved.getSenderRole())) {
            room.setUnreadCount(0);
        }
        ChatRoom updatedRoom = roomRepository.save(room);

        // Broadcast message to everyone in the room
        messagingTemplate.convertAndSend("/topic/room/" + saved.getRoomId(), saved);
        // Update agent room list in realtime
        messagingTemplate.convertAndSend("/topic/rooms", updatedRoom);
        return saved;
    }

    @Transactional
    public ChatRoom markAsRead(String roomId) {
        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phòng chat: " + roomId));
        room.setUnreadCount(0);
        ChatRoom saved = roomRepository.save(room);
        messagingTemplate.convertAndSend("/topic/rooms", saved);
        return saved;
    }

    @Transactional
    public ChatRoom closeRoom(String roomId) {
        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phòng chat: " + roomId));
        room.setStatus("CLOSED");
        room.setLastMessage("Phiên hỗ trợ đã kết thúc");
        room.setUnreadCount(0);
        room.setUpdatedAt(LocalDateTime.now());
        ChatRoom savedRoom = roomRepository.save(room);

        ChatMessage closeMsg = ChatMessage.builder()
                .roomId(roomId)
                .sender("Hệ thống")
                .senderRole("SYSTEM")
                .type("CLOSE")
                .content("Phiên hỗ trợ đã được đóng bởi nhân viên. Cảm ơn bạn đã liên hệ!")
                .timestamp(LocalDateTime.now())
                .build();
        messageRepository.save(closeMsg);

        messagingTemplate.convertAndSend("/topic/room/" + roomId, closeMsg);
        messagingTemplate.convertAndSend("/topic/rooms", savedRoom);
        return savedRoom;
    }
}

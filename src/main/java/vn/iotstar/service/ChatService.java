package vn.iotstar.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.TypingEvent;
import vn.iotstar.entity.ChatMessage;
import vn.iotstar.entity.ChatRoom;
import vn.iotstar.repository.ChatMessageRepository;
import vn.iotstar.repository.ChatRoomRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRoomRepository roomRepository;
    private final ChatMessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final BotService botService;

    private final ScheduledExecutorService botScheduler = Executors.newScheduledThreadPool(2);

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
                .mode("BOT")
                .lastMessage("Trợ lý tự động đã sẵn sàng hỗ trợ")
                .unreadCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        room = roomRepository.save(room);

        ChatMessage welcome = ChatMessage.builder()
                .roomId(roomId)
                .sender("Trợ lý AI")
                .senderRole("BOT")
                .type("CHAT")
                .content("Xin chào **" + cleanName + "**! Mình là **Trợ lý tự động** hỗ trợ về **" + cleanTopic + "**.\n"
                        + "Bạn có thể chọn nhanh câu hỏi bên dưới hoặc nhập tin nhắn. Nếu cần hỗ trợ trực tiếp, hãy bấm **\"Gặp nhân viên\"** nhé!")
                .timestamp(LocalDateTime.now())
                .build();
        messageRepository.save(welcome);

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
            if (!"BOT".equalsIgnoreCase(room.getMode())) {
                room.setUnreadCount(room.getUnreadCount() + 1);
            }
        } else if ("AGENT".equalsIgnoreCase(saved.getSenderRole())) {
            if (!"HUMAN".equalsIgnoreCase(room.getMode())) {
                room.setMode("HUMAN");
                broadcastSystemMessage(room.getId(), "Nhân viên hỗ trợ đã tham gia cuộc trò chuyện.", "SYSTEM");
            }
            room.setUnreadCount(0);
        }

        ChatRoom updatedRoom = roomRepository.save(room);

        messagingTemplate.convertAndSend("/topic/room/" + saved.getRoomId(), saved);
        messagingTemplate.convertAndSend("/topic/rooms", updatedRoom);

        if ("CUSTOMER".equalsIgnoreCase(saved.getSenderRole()) && "BOT".equalsIgnoreCase(updatedRoom.getMode())) {
            if (botService.isRequestingHuman(saved.getContent())) {
                requestHumanAgent(updatedRoom.getId());
            } else {
                scheduleBotReply(updatedRoom.getId(), saved.getContent());
            }
        }

        return saved;
    }

    private void scheduleBotReply(String roomId, String customerContent) {
        messagingTemplate.convertAndSend("/topic/room/" + roomId + "/typing",
                new TypingEvent(roomId, "Trợ lý AI", "BOT", true));

        botScheduler.schedule(() -> {
            try {
                ChatRoom latest = roomRepository.findById(roomId).orElse(null);
                if (latest == null || "CLOSED".equalsIgnoreCase(latest.getStatus())
                        || !"BOT".equalsIgnoreCase(latest.getMode())) {
                    return;
                }

                String replyText = botService.generateReply(customerContent);
                ChatMessage botMsg = ChatMessage.builder()
                        .roomId(roomId)
                        .sender("Trợ lý AI")
                        .senderRole("BOT")
                        .type("CHAT")
                        .content(replyText)
                        .timestamp(LocalDateTime.now())
                        .build();
                botMsg = messageRepository.save(botMsg);

                latest.setLastMessage(replyText.replace("**", ""));
                latest.setUpdatedAt(LocalDateTime.now());
                roomRepository.save(latest);

                messagingTemplate.convertAndSend("/topic/room/" + roomId + "/typing",
                        new TypingEvent(roomId, "Trợ lý AI", "BOT", false));
                messagingTemplate.convertAndSend("/topic/room/" + roomId, botMsg);
                messagingTemplate.convertAndSend("/topic/rooms", latest);
            } catch (Exception ignored) {
                messagingTemplate.convertAndSend("/topic/room/" + roomId + "/typing",
                        new TypingEvent(roomId, "Trợ lý AI", "BOT", false));
            }
        }, 650, TimeUnit.MILLISECONDS);
    }

    @Transactional
    public ChatRoom requestHumanAgent(String roomId) {
        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phòng chat: " + roomId));
        if ("CLOSED".equalsIgnoreCase(room.getStatus())
                || "HUMAN".equalsIgnoreCase(room.getMode())
                || "WAITING_AGENT".equalsIgnoreCase(room.getMode())) {
            return room;
        }

        room.setMode("WAITING_AGENT");
        room.setUnreadCount(room.getUnreadCount() + 1);
        room.setLastMessage("Khách hàng yêu cầu gặp nhân viên hỗ trợ");
        room.setUpdatedAt(LocalDateTime.now());
        ChatRoom saved = roomRepository.save(room);

        broadcastSystemMessage(roomId,
                "Đã chuyển yêu cầu đến nhân viên hỗ trợ. Vui lòng chờ trong giây lát...", "HANDOFF");
        messagingTemplate.convertAndSend("/topic/rooms", saved);
        return saved;
    }

    @Transactional
    public ChatRoom agentTakeover(String roomId) {
        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phòng chat: " + roomId));
        if ("CLOSED".equalsIgnoreCase(room.getStatus())) {
            return room;
        }
        room.setMode("HUMAN");
        room.setUnreadCount(0);
        room.setUpdatedAt(LocalDateTime.now());
        ChatRoom saved = roomRepository.save(room);

        broadcastSystemMessage(roomId,
                "Nhân viên hỗ trợ đã tiếp nhận cuộc trò chuyện trực tiếp.", "SYSTEM");
        messagingTemplate.convertAndSend("/topic/rooms", saved);
        return saved;
    }

    @Transactional
    public ChatRoom returnToBot(String roomId) {
        ChatRoom room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phòng chat: " + roomId));
        if ("CLOSED".equalsIgnoreCase(room.getStatus())) {
            return room;
        }
        room.setMode("BOT");
        room.setUnreadCount(0);
        room.setUpdatedAt(LocalDateTime.now());
        ChatRoom saved = roomRepository.save(room);

        broadcastSystemMessage(roomId,
                "Trợ lý tự động đã quay lại hỗ trợ bạn.", "SYSTEM");
        messagingTemplate.convertAndSend("/topic/rooms", saved);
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

        broadcastSystemMessage(roomId,
                "Phiên hỗ trợ đã được đóng bởi nhân viên. Cảm ơn bạn đã liên hệ!", "CLOSE");
        messagingTemplate.convertAndSend("/topic/rooms", savedRoom);
        return savedRoom;
    }

    private void broadcastSystemMessage(String roomId, String content, String type) {
        ChatMessage sys = ChatMessage.builder()
                .roomId(roomId)
                .sender("Hệ thống")
                .senderRole("SYSTEM")
                .type(type)
                .content(content)
                .timestamp(LocalDateTime.now())
                .build();
        sys = messageRepository.save(sys);
        messagingTemplate.convertAndSend("/topic/room/" + roomId, sys);
    }
}

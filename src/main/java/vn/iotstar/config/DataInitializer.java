package vn.iotstar.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import vn.iotstar.entity.ChatMessage;
import vn.iotstar.entity.ChatRoom;
import vn.iotstar.repository.ChatMessageRepository;
import vn.iotstar.repository.ChatRoomRepository;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ChatRoomRepository roomRepository;
    private final ChatMessageRepository messageRepository;

    @Override
    public void run(String... args) {
        if (roomRepository.count() == 0) {
            ChatRoom demoRoom = ChatRoom.builder()
                    .id("RM-DEMO01")
                    .customerName("Trần Minh Quân")
                    .topic("Hỗ trợ đơn hàng")
                    .status("OPEN")
                    .mode("WAITING_AGENT")
                    .lastMessage("Mình cần gặp nhân viên kiểm tra giúp đơn #1024 ạ.")
                    .unreadCount(1)
                    .createdAt(LocalDateTime.now().minusMinutes(10))
                    .updatedAt(LocalDateTime.now().minusMinutes(2))
                    .build();
            roomRepository.save(demoRoom);

            messageRepository.save(ChatMessage.builder()
                    .roomId("RM-DEMO01")
                    .sender("Trợ lý AI")
                    .senderRole("BOT")
                    .type("CHAT")
                    .content("Xin chào **Trần Minh Quân**! Mình là **Trợ lý tự động**. Bạn cần hỗ trợ gì hôm nay?")
                    .timestamp(LocalDateTime.now().minusMinutes(10))
                    .build());

            messageRepository.save(ChatMessage.builder()
                    .roomId("RM-DEMO01")
                    .sender("Trần Minh Quân")
                    .senderRole("CUSTOMER")
                    .type("CHAT")
                    .content("Mình cần gặp nhân viên kiểm tra giúp đơn #1024 ạ.")
                    .timestamp(LocalDateTime.now().minusMinutes(3))
                    .build());

            messageRepository.save(ChatMessage.builder()
                    .roomId("RM-DEMO01")
                    .sender("Hệ thống")
                    .senderRole("SYSTEM")
                    .type("HANDOFF")
                    .content("Đã chuyển yêu cầu đến nhân viên hỗ trợ. Vui lòng chờ trong giây lát...")
                    .timestamp(LocalDateTime.now().minusMinutes(2))
                    .build());
        }
    }
}

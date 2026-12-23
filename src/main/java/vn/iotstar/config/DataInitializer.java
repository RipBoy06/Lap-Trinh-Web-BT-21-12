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
                    .lastMessage("Chào shop, mình muốn kiểm tra trạng thái đơn hàng #1024 ạ.")
                    .unreadCount(1)
                    .createdAt(LocalDateTime.now().minusMinutes(10))
                    .updatedAt(LocalDateTime.now().minusMinutes(2))
                    .build();
            roomRepository.save(demoRoom);

            messageRepository.save(ChatMessage.builder()
                    .roomId("RM-DEMO01")
                    .sender("Hệ thống")
                    .senderRole("SYSTEM")
                    .type("SYSTEM")
                    .content("Chào Trần Minh Quân! Nhân viên hỗ trợ sẽ phản hồi bạn trong giây lát.")
                    .timestamp(LocalDateTime.now().minusMinutes(10))
                    .build());

            messageRepository.save(ChatMessage.builder()
                    .roomId("RM-DEMO01")
                    .sender("Trần Minh Quân")
                    .senderRole("CUSTOMER")
                    .type("CHAT")
                    .content("Chào shop, mình muốn kiểm tra trạng thái đơn hàng #1024 ạ.")
                    .timestamp(LocalDateTime.now().minusMinutes(2))
                    .build());
        }
    }
}

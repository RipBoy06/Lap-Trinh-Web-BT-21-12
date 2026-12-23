# SpringBoot_WebSocket_Chat — SupportDesk (Bài tập 11)

Hệ thống **Chat hỗ trợ khách hàng** thời gian thực kết hợp **Trợ lý AI tự động (Chatbot)** và **Chuyển tiếp cho nhân viên hỗ trợ trực tiếp (Human Handoff)**, xây dựng bằng **Spring Boot 3.3.5 + WebSocket (STOMP + SockJS) + Thymeleaf + H2 In-Memory Database**.

## 1. Cơ chế hoạt động của WebSocket
- **HTTP thông thường**: Request–Response (client hỏi mới nhận phản hồi, đóng kết nối sau mỗi lần).
- **WebSocket**: Bắt đầu bằng HTTP Handshake (`Upgrade: websocket`), sau đó duy trì kênh **TCP song công (full-duplex)** để Server và Client đẩy dữ liệu hai chiều theo thời gian thực với độ trễ thấp.
- **SockJS (`/ws`)**: Tự động fallback nếu môi trường không hỗ trợ WebSocket thuần.
- **STOMP**: Định tuyến pub/sub rõ ràng:
  - Client gửi tin nhắn lên `/app/chat/{roomId}` và sự kiện đang nhập lên `/app/typing/{roomId}`.
  - Server xử lý, lưu DB, gọi `BotService` (nếu đang ở chế độ `BOT`) và broadcast về `/topic/room/{roomId}`, `/topic/room/{roomId}/typing`, `/topic/rooms`.

## 2. Luồng Chatbot → Nhân viên thật (Human Handoff)
- **`BOT` (Tự động)**: Khi khách tạo phiên chat, Trợ lý AI chào và tự động trả lời các câu hỏi phổ biến (đơn hàng, giao hàng, đổi trả/bảo hành, thanh toán, khuyến mãi, tài khoản, giờ làm việc). Có sẵn các nút câu hỏi gợi ý.
- **`WAITING_AGENT` (Chờ nhân viên)**: Khách bấm **"Gặp nhân viên"** (hoặc gõ từ khóa như *"gặp nhân viên"*, *"tư vấn viên"*, *"người thật"*). Phiên chat được đẩy lên đầu danh sách bên Agent Dashboard với nhãn nhấp nháy.
- **`HUMAN` (Trực tiếp)**: Nhân viên bấm **"Tiếp nhận hỗ trợ"** (hoặc gửi tin trả lời trực tiếp) — Bot tự động dừng để nhân viên trò chuyện 1-1 với khách.
- **`CLOSED` (Đã đóng)**: Nhân viên có thể **Trả về Bot** hoặc **Đóng phiên chat**.

## 3. Cách chạy
- **Yêu cầu:** Java 17, Maven 3.9+
- **Lệnh chạy:**
  ```bash
  mvn spring-boot:run
  ```
- **Truy cập:**
  - Trang chủ: `http://localhost:8090`
  - Khách hàng: `http://localhost:8090/customer`
  - Nhân viên hỗ trợ: `http://localhost:8090/agent`
  - H2 Console: `http://localhost:8090/h2-console` (`jdbc:h2:mem:chat_support`, user: `sa`, password trống)

*(Mở song song 2 tab `/customer` và `/agent` để trải nghiệm trọn vẹn luồng Bot trả lời tự động → Gặp nhân viên thật → Tiếp nhận → Trả lời trực tiếp.)*

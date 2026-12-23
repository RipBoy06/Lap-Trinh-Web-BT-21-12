# SpringBoot_WebSocket_Chat — Chat Hỗ Trợ Khách Hàng (Bài tập 11)

Ứng dụng chat hỗ trợ khách hàng thời gian thực sử dụng **Spring Boot 3.3.5 + WebSocket (STOMP + SockJS) + Thymeleaf + H2 In-Memory Database**.

## 1. Cơ chế hoạt động của WebSocket
- **HTTP thông thường** hoạt động theo mô hình *Request–Response* (mỗi lần client gửi yêu cầu mới nhận phản hồi và đóng kết nối).
- **WebSocket** bắt đầu bằng một **HTTP Handshake** (`Upgrade: websocket`), sau đó giữ một kết nối **TCP song công (full-duplex)** liên tục giữa Client và Server.
- Cả hai phía có thể chủ động đẩy dữ liệu (push) cho nhau theo thời gian thực với độ trễ rất thấp mà không cần polling.
- Trong project này:
  - **SockJS (`/ws`)**: tạo lớp dự phòng (fallback) cho trình duyệt/proxy không hỗ trợ WebSocket thuần.
  - **STOMP (Simple Text Oriented Messaging Protocol)**: định nghĩa cấu trúc message và các kênh pub/sub:
    - Client gửi tin lên `/app/chat/{roomId}` và sự kiện đang nhập lên `/app/typing/{roomId}`.
    - Server xử lý qua `@MessageMapping`, lưu DB, rồi broadcast tới `/topic/room/{roomId}` và `/topic/rooms`.

## 2. Chức năng chính
- **Trang chọn vai trò (`/`)**: Vào nhanh giao diện Khách hàng hoặc Nhân viên hỗ trợ.
- **Khách hàng (`/customer`)**: Tạo phiên hỗ trợ riêng theo tên & chủ đề, chat realtime, xem trạng thái kết nối, chỉ báo *đang nhập...*, lưu phiên trong `sessionStorage`.
- **Nhân viên hỗ trợ (`/agent`)**: Danh sách phòng chat cập nhật realtime, badge tin nhắn chưa đọc, trả lời trực tiếp, chỉ báo *đang nhập...*, đóng phiên hỗ trợ.
- **Lưu trữ lịch sử**: Lưu phòng chat và tin nhắn bằng Spring Data JPA (H2 in-memory, chạy ngay không cần cài DB ngoài).

## 3. Yêu cầu & Cách chạy
- **Yêu cầu:** Java 17, Maven 3.9+
- **Chạy ứng dụng:**
  ```bash
  mvn spring-boot:run
  ```
- **Truy cập:**
  - Trang chủ: `http://localhost:8090`
  - Khách hàng: `http://localhost:8090/customer`
  - Nhân viên hỗ trợ: `http://localhost:8090/agent`
  - H2 Console: `http://localhost:8090/h2-console` (`jdbc:h2:mem:chat_support`, user: `sa`, password trống)

*(Mở song song 2 tab `/customer` và `/agent` để kiểm thử chat thời gian thực.)*

package vn.iotstar.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_rooms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRoom {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(length = 120)
    private String topic;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "OPEN"; // OPEN or CLOSED

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String mode = "BOT"; // BOT, WAITING_AGENT, HUMAN

    @Column(length = 500)
    private String lastMessage;

    @Column(nullable = false)
    @Builder.Default
    private int unreadCount = 0;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

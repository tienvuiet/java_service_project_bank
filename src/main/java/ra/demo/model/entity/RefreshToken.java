package ra.demo.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_tokens")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Chuỗi refresh token
    private String token;

    // Thời gian hết hạn
    private LocalDateTime expiryDate;

    // Đã bị thu hồi hay chưa
    private Boolean revoked;

    // Ngày tạo
    private LocalDateTime createdAt;

    /*
     * N-1:
     * Nhiều RefreshToken thuộc cùng một User
     */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private Users user;
}
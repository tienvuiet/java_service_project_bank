package ra.demo.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Users {

    // Khóa chính
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tên đăng nhập
    @Column(nullable = false, unique = true)
    private String username;

    // Mật khẩu đã mã hóa BCrypt
    @Column(nullable = false)
    private String password;

    private String transactionPin;

    // Số điện thoại
    @Column(unique = true)
    private String phoneNumber;

    // Email
    @Column(unique = true)
    private String email;

    // Trạng thái tài khoản
    private Boolean isActive;

    // Đã xác thực eKYC hay chưa
    private Boolean isKyc;

    // Ngày tạo tài khoản
    private LocalDateTime createdAt;

    /*
     * N-N:
     * Một User có nhiều Role
     * Một Role có thể gán cho nhiều User
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private List<Role> roles;

    /*
     * 1-N:
     * Một User có thể mở nhiều tài khoản ngân hàng
     */
    @OneToMany(mappedBy = "user")
    private List<Account> accounts;

    /*
     * 1-1:
     * Một User chỉ có một hồ sơ KYC
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private KycProfile kycProfile;

    /*
     * 1-N:
     * Một User có thể sở hữu nhiều RefreshToken
     */
    @OneToMany(mappedBy = "user")
    private List<RefreshToken> refreshTokens;
}

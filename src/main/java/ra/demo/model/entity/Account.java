package ra.demo.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Số tài khoản ngân hàng
    @Column(unique = true)
    private String accountNumber;

    // Số dư
    private BigDecimal balance;
    /*
     * Loại tài khoản
     * SAVING  : tài khoản tiết kiệm
     * PAYMENT : tài khoản thanh toán
     */
    private String accountType;
    /*
     * Số tiền đang bị phong tỏa (không được sử dụng)
     *
     * Số dư khả dụng = balance - holdAmount
     */
    private BigDecimal holdAmount;

    // Loại tiền tệ
    private String currency;

    // PIN giao dịch (BCrypt)
    // Trạng thái tài khoản
    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /*
     * N-1:
     * Nhiều tài khoản thuộc một User
     */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private Users user;

    /*
     * Các giao dịch gửi đi
     */
    @OneToMany(mappedBy = "fromAccount")
    private List<Transaction> sentTransactions;

    /*
     * Các giao dịch nhận vào
     */
    @OneToMany(mappedBy = "toAccount")
    private List<Transaction> receivedTransactions;
}

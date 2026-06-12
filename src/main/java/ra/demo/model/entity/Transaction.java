package ra.demo.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * Mã giao dịch duy nhất
     * Ví dụ: TXN20260610123001
     */
    @Column(unique = true)
    private String transactionCode;

    /*
     * Số tiền giao dịch
     * Dùng BigDecimal để đảm bảo độ chính xác với tiền tệ
     */
    private BigDecimal amount;

    /*
     * Nội dung chuyển khoản
     * Ví dụ: "Chuyen tien hoc phi"
     */
    private String description;

    /*
     * Loại giao dịch
     * INTERNAL : chuyển nội bộ
     * EXTERNAL : chuyển liên ngân hàng
     */
    private String transferType;

    /*
     * Mã ngân hàng nhận
     * Chỉ sử dụng khi chuyển liên ngân hàng
     * Ví dụ: VCB, TCB, BIDV,...
     */
    private String targetBankCode;

    /*
     * Số tài khoản nhận ở ngân hàng khác
     * Chỉ dùng cho giao dịch liên ngân hàng
     */
    private String targetAccountNumber;

    /*
     * Trạng thái giao dịch
     *
     * SUCCESS : thành công
     * FAILED  : thất bại
     * PENDING : đang xử lý
     */
    private String status;

    /*
     * Thời điểm tạo giao dịch
     */
    private LocalDateTime createdAt;
    @ManyToOne
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;
    @ManyToOne
    @JoinColumn(name = "to_account_id")
    private Account toAccount;
}
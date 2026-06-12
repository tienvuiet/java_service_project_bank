package ra.demo.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "kyc_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KycProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // CCCD / Passport
    private String idNumber;

    // Họ tên trên giấy tờ
    private String fullName;

    // Ngày sinh
    private LocalDate dob;

    // Giới tính
    private String sex;

    // Địa chỉ
    private String address;

    // Link ảnh CCCD trên Cloudinary hoặc AWS S3
    private String idCardFrontUrl;

    /*
     * Trạng thái hồ sơ:
     * PENDING
     * CONFIRM
     * REJECT
     */
    @Enumerated(EnumType.STRING)
    private Status status;

    // Ngày xác thực
    private LocalDateTime verifiedAt;

    // Ngày tạo hồ sơ
    private LocalDateTime createdAt;

    /*
     * 1-1:
     * Hồ sơ KYC thuộc về duy nhất 1 User
     */
    @OneToOne
    @JoinColumn(name = "user_id")
    private Users user;
}
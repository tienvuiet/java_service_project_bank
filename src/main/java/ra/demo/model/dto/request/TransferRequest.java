package ra.demo.model.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class TransferRequest {
    @NotNull(message = "Tai khoan nguon khong duoc de trong")
    @Positive(message = "Tai khoan nguon phai lon hon 0")
    private Long sourceAccountId;

    @Positive(message = "Tai khoan dich phai lon hon 0")
    private Long targetAccountId;

    @Pattern(regexp = "^[0-9]{10,20}$", message = "So tai khoan dich phai gom 10 den 20 chu so")
    private String targetAccountNumber;

    @Pattern(regexp = "^[A-Za-z0-9]{2,20}$", message = "Ma ngan hang dich phai gom 2 den 20 ky tu chu hoac so")
    private String targetBankCode;

    @NotNull(message = "So tien khong duoc de trong")
    @DecimalMin(value = "1.0", inclusive = true, message = "So tien chuyen phai lon hon 0")
    private BigDecimal amount;

    @Size(max = 255, message = "Noi dung chuyen tien khong duoc vuot qua 255 ky tu")
    private String description;

    @Pattern(regexp = "(?i)^(INTERNAL|INTERBANK)$", message = "transferType chi chap nhan INTERNAL hoac INTERBANK")
    private String transferType;

    @Pattern(regexp = "^[0-9]{6}$", message = "PIN giao dich phai gom 6 chu so")
    private String transactionPin;

    @AssertTrue(message = "Can targetAccountId hoac targetAccountNumber")
    public boolean isTargetProvided() {
        return targetAccountId != null || StringUtils.hasText(targetAccountNumber);
    }
}

package ra.demo.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AccountUpdateRequest {
    @DecimalMin(value = "0.0", inclusive = true, message = "So du khong duoc am")
    private BigDecimal balance;

    @Pattern(regexp = "(?i)^(PAYMENT|SAVING)$", message = "Loai tai khoan chi chap nhan PAYMENT hoac SAVING")
    private String accountType;

    @DecimalMin(value = "0.0", inclusive = true, message = "So tien tam giu khong duoc am")
    private BigDecimal holdAmount;

    @Pattern(regexp = "^[A-Za-z]{3}$", message = "Tien te phai gom 3 chu cai")
    private String currency;

    @Pattern(regexp = "^[0-9]{6}$", message = "PIN giao dich phai gom 6 chu so")
    private String transactionPin;

    private Boolean active;
}

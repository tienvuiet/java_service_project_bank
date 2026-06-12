package ra.demo.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AccountBalanceResponse {
    private String accountNumber;
    private String accountType;
    private String currency;
    private BigDecimal actualBalance;
    private BigDecimal availableBalance;
    private BigDecimal holdAmount;
    private LocalDateTime lastUpdated;
    private String status;
}

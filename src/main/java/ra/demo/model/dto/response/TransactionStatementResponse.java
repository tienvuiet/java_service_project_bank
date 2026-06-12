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
public class TransactionStatementResponse {
    private Long transactionId;
    private String transactionCode;
    private String direction;
    private String transferType;
    private String sourceAccountNumber;
    private String targetAccountNumber;
    private String targetBankCode;
    private BigDecimal amount;
    private String description;
    private String status;
    private LocalDateTime createdAt;
}

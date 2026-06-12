package ra.demo.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ra.demo.model.dto.request.TransferRequest;
import ra.demo.model.dto.response.TransactionStatementResponse;
import ra.demo.model.dto.response.TransferResponse;

import java.time.LocalDateTime;

public interface TransactionService {
    TransferResponse transfer(TransferRequest request);
    Page<TransactionStatementResponse> getStatement(
            Long accountId,
            Long userId,
            String status,
            String transferType,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable
    );
}

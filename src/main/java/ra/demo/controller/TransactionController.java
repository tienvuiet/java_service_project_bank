package ra.demo.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ra.demo.model.dto.request.TransferRequest;
import ra.demo.model.dto.response.ApiDataResponse;
import ra.demo.model.dto.response.TransactionStatementResponse;
import ra.demo.model.dto.response.TransferResponse;
import ra.demo.service.TransactionService;

import java.time.LocalDateTime;
import java.util.Set;

@RestController
@RequestMapping({"/api/v1/transactions", "/api/transactions"})
@RequiredArgsConstructor
public class TransactionController {
    private static final Set<String> ALLOWED_STATEMENT_SORT_FIELDS = Set.of(
            "createdAt",
            "amount",
            "status",
            "transferType",
            "transactionCode"
    );

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    public ResponseEntity<ApiDataResponse<TransferResponse>> transfer(@Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Chuyen tien thanh cong",
                transactionService.transfer(request),
                null,
                HttpStatus.OK
        ));
    }

    @GetMapping("/statement")
    public ResponseEntity<ApiDataResponse<Page<TransactionStatementResponse>>> getStatement(
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String transferType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        if (!ALLOWED_STATEMENT_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("sortBy chi chap nhan: " + ALLOWED_STATEMENT_SORT_FIELDS);
        }
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Lay sao ke giao dich thanh cong",
                transactionService.getStatement(
                        accountId,
                        userId,
                        status,
                        transferType,
                        fromDate,
                        toDate,
                        PageRequest.of(page, size, sort)
                ),
                null,
                HttpStatus.OK
        ));
    }
}

package ra.demo.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ra.demo.model.dto.request.TransferRequest;
import ra.demo.model.dto.response.TransferResponse;

@Aspect
@Component
@Slf4j
public class TransactionAuditAspect {
    private static final Logger AUDIT_LOGGER = LoggerFactory.getLogger("ra.demo.audit");

    @AfterReturning(
            pointcut = "execution(* ra.demo.service.TransactionService.transfer(..)) && args(request)",
            returning = "response"
    )
    public void logTransferSuccess(TransferRequest request, TransferResponse response) {
        if ("SUCCESS".equals(response.getStatus())) {
            AUDIT_LOGGER.info(
                    "[AUDIT] Account {} transferred {} to Account {}. transactionCode={}, transferType={}",
                    response.getSourceAccountNumber(),
                    response.getAmount(),
                    response.getTargetAccountNumber(),
                    response.getTransactionCode(),
                    response.getTransferType()
            );
            return;
        }

        AUDIT_LOGGER.info(
                "[AUDIT] Account {} initiated {} transfer of {} to Account {}. transactionCode={}, status={}",
                response.getSourceAccountNumber(),
                response.getTransferType(),
                response.getAmount(),
                response.getTargetAccountNumber(),
                response.getTransactionCode(),
                response.getStatus()
        );
    }

    @AfterThrowing(
            pointcut = "execution(* ra.demo.service.TransactionService.transfer(..)) && args(request)",
            throwing = "ex"
    )
    public void logTransferFailure(TransferRequest request, Throwable ex) {
        AUDIT_LOGGER.warn(
                "[AUDIT] Transfer failed. sourceAccountId={}, targetAccountId={}, targetAccountNumber={}, amount={}, reason={}",
                request.getSourceAccountId(),
                request.getTargetAccountId(),
                request.getTargetAccountNumber(),
                request.getAmount(),
                ex.getMessage()
        );
    }
}

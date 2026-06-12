package ra.demo.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ra.demo.model.dto.request.AccountCreateRequest;
import ra.demo.model.dto.request.AccountUpdateRequest;
import ra.demo.model.dto.response.AccountBalanceResponse;
import ra.demo.model.dto.response.AccountResponse;

public interface AccountManagementService {
    Page<AccountResponse> getAccounts(Pageable pageable);
    AccountResponse getAccount(Long id);
    AccountResponse createAccount(AccountCreateRequest request);
    AccountResponse updateAccount(Long id, AccountUpdateRequest request);
    AccountResponse deactivateAccount(Long id);
    AccountBalanceResponse getBalance(Long userId, String accountNumber);
}

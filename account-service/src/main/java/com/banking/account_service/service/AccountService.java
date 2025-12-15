package com.banking.account_service.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.bank_common.exception.AcctNotFoundException;
import com.bank.bank_common.exception.UserNotFoundException;
import com.banking.account_service.client.UserClient;
import com.banking.account_service.dto.AccountDTO;
import com.banking.account_service.dto.AccountResponseDTO;
import com.banking.account_service.dto.UserDTO;
import com.banking.account_service.entity.Account;
import com.banking.account_service.repository.AccountRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserClient userClient;

    public AccountService(AccountRepository accountRepository, UserClient userClient) {
        this.accountRepository = accountRepository;
        this.userClient = userClient;
    }
    public AccountResponseDTO createAccount(AccountDTO accountDTO) {
        UserDTO user = userClient.getUserById(accountDTO.getUserId());
        if (user == null || user.getId() == null) {
            throw new UserNotFoundException("User not found for ID: " + accountDTO.getUserId());
        }

        Account account = new Account();
        account.setUserId(accountDTO.getUserId());
        account.setBalance(accountDTO.getBalance());
        account.setType(accountDTO.getType());

        Account saved = accountRepository.save(account);
        return new AccountResponseDTO(saved, user);
    }
    @CircuitBreaker(name = "userService", fallbackMethod = "getAccountWithUserFallback")
    public AccountResponseDTO getAccountWithUser(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AcctNotFoundException("Account not found"));

        UserDTO user = userClient.getUserById(account.getUserId());
        return new AccountResponseDTO(account, user);
    }
    public AccountResponseDTO getAccountWithUserFallback(Long accountId, Throwable t) {
        Optional<Account> accountOpt = accountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return new AccountResponseDTO(null, null);
        }

        UserDTO fallbackUser = new UserDTO();
        fallbackUser.setMessage("User Service unavailable. Showing account only.");

        return new AccountResponseDTO(accountOpt.get(), fallbackUser);
    }
	public List<AccountResponseDTO> getAllAccounts() {
		    return accountRepository.findAll()
		            .stream()
		            .map(account -> new AccountResponseDTO(
		                    account,
		                    userClient.getUserById(account.getUserId())
		            ))
		            .toList();
		}
	public AccountResponseDTO getAccountByUserId(Long userId) {
	    Account account = accountRepository.findByUserId(userId)
	            .orElseThrow(() -> new AcctNotFoundException("Account not found for user: " + userId));

	    UserDTO user = userClient.getUserById(account.getUserId());
	    return new AccountResponseDTO(account, user);
	}
	@Transactional
	public void updateBalance(Long userId, BigDecimal amount, String operationType) {
	    Account account = accountRepository.findByUserId(userId)
	            .orElseThrow(() -> new AcctNotFoundException("Account not found"));

	    BigDecimal newBalance;
	    if ("CREDIT".equalsIgnoreCase(operationType)) {
	        newBalance = account.getBalance().add(amount);
	    } else if ("DEBIT".equalsIgnoreCase(operationType)) {
	        if (account.getBalance().compareTo(amount) < 0) {
	            throw new RuntimeException("Insufficient funds");
	        }
	        newBalance = account.getBalance().subtract(amount);
	    } else {
	        throw new RuntimeException("Invalid operationType: " + operationType);
	    }

	    account.setBalance(newBalance);
	    accountRepository.save(account);
	}


}

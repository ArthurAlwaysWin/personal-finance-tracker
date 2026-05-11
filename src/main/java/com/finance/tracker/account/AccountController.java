package com.finance.tracker.account;

import com.finance.tracker.account.dto.AccountResponse;
import com.finance.tracker.account.dto.CreateAccountRequest;
import com.finance.tracker.account.dto.UpdateAccountRequest;
import com.finance.tracker.auth.AuthPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    public Page<AccountResponse> list(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestParam(defaultValue = "false") boolean includeDeleted,
            Pageable pageable) {
        return accountService.findAll(principal.userId(), includeDeleted, pageable);
    }

    @GetMapping("/{id}")
    public AccountResponse get(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable Long id) {
        return accountService.findById(principal.userId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@AuthenticationPrincipal AuthPrincipal principal,
                                  @Valid @RequestBody CreateAccountRequest request) {
        return accountService.create(principal.userId(), request);
    }

    @PutMapping("/{id}")
    public AccountResponse update(@AuthenticationPrincipal AuthPrincipal principal,
                                  @PathVariable Long id,
                                  @Valid @RequestBody UpdateAccountRequest request) {
        return accountService.update(principal.userId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable Long id) {
        accountService.softDelete(principal.userId(), id);
    }
}

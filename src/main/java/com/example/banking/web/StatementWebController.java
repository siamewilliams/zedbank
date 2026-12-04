package com.example.banking.web;

import com.example.banking.repository.AccountRepository;
import com.example.banking.repository.CustomerRepository;
import com.example.banking.service.StatementService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/web/statements")
@RequiredArgsConstructor
public class StatementWebController {

    private final StatementService statementService;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;

    @GetMapping
    public String view(@RequestParam(required = false) String accountNumber,
                       @RequestParam(required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                       @RequestParam(required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
                       @AuthenticationPrincipal UserDetails user,
                       Model model) {
        if (accountNumber != null && !accountNumber.isBlank()) {
            var maybeCustomer = customerRepository.findByUserUsername(user.getUsername());
            if (maybeCustomer.isPresent() && !accountRepository.existsByCustomerIdAndAccountNumber(
                    maybeCustomer.get().getId(), accountNumber)) {
                model.addAttribute("error", "You do not have access to this account.");
                return "statements/view";
            }

            LocalDateTime start = from != null ? from : LocalDateTime.now().minusMonths(1);
            LocalDateTime end = to != null ? to : LocalDateTime.now();
            try {
                model.addAttribute("statement", statementService.generate(accountNumber, start, end));
            } catch (Exception ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        return "statements/view";
    }
}

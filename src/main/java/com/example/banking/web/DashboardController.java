package com.example.banking.web;

import com.example.banking.dto.response.AccountResponse;
import com.example.banking.entity.User;
import com.example.banking.repository.CustomerRepository;
import com.example.banking.repository.UserRepository;
import com.example.banking.service.AccountService;
import com.example.banking.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/web/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AccountService accountService;
    private final TransactionService transactionService;

    @GetMapping
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        model.addAttribute("username", user.getUsername());
        model.addAttribute("role", user.getRoles().iterator().next().getName());

        var customer = customerRepository.findByUserUsername(user.getUsername());
        List<AccountResponse> accounts;
        if (customer.isPresent()) {
            var c = customer.get();
            accounts = accountService.getByCustomer(c.getId());
            model.addAttribute("customerId", c.getId());
            model.addAttribute("customerName", c.getFirstName() + " " + c.getLastName());
        } else {
            accounts = accountService.getAllAccounts();
        }

        BigDecimal total = accounts.stream()
            .map(AccountResponse::balance)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Long> accountIds = accounts.stream().map(AccountResponse::id).toList();
        model.addAttribute("accounts", accounts);
        model.addAttribute("accountCount", accounts.size());
        model.addAttribute("totalBalance", total);
        model.addAttribute("transactionCount", transactionService.countForAccounts(accountIds));
        model.addAttribute("recentTransactions", transactionService.recentForAccounts(accountIds, 6));
        model.addAttribute("isCustomer", customer.isPresent());
        return "dashboard";
    }
}

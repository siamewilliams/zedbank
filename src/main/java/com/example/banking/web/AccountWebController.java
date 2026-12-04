package com.example.banking.web;

import com.example.banking.dto.request.CreateAccountRequest;
import com.example.banking.entity.AccountType;
import com.example.banking.repository.AccountRepository;
import com.example.banking.repository.CustomerRepository;
import com.example.banking.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/web/accounts")
@RequiredArgsConstructor
public class AccountWebController {

    private final AccountService accountService;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;

    @GetMapping
    public String list(@RequestParam(required = false) Long customerId,
                       @AuthenticationPrincipal UserDetails user,
                       Model model) {
        var maybeCustomer = customerRepository.findByUserUsername(user.getUsername());
        if (maybeCustomer.isPresent()) {
            var c = maybeCustomer.get();
            model.addAttribute("accounts", accountService.getByCustomer(c.getId()));
            model.addAttribute("customerId", c.getId());
        } else if (customerId != null) {
            model.addAttribute("accounts", accountService.getByCustomer(customerId));
            model.addAttribute("customerId", customerId);
        } else {
            model.addAttribute("accounts", accountService.getAllAccounts());
        }
        return "accounts/list";
    }

    @GetMapping("/create")
    public String createForm(@RequestParam(required = false) Long customerId, Model model) {
        CreateAccountRequest req = new CreateAccountRequest();
        if (customerId != null) req.setCustomerId(customerId);
        model.addAttribute("createAccountRequest", req);
        model.addAttribute("accountTypes", AccountType.values());
        model.addAttribute("customers", customerRepository.findAll(Sort.by("firstName")));
        return "accounts/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("createAccountRequest") CreateAccountRequest req,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("accountTypes", AccountType.values());
            model.addAttribute("customers", customerRepository.findAll(Sort.by("firstName")));
            return "accounts/create";
        }
        try {
            var created = accountService.createAccount(req);
            redirect.addFlashAttribute("message", "Account created: " + created.accountNumber());
            return "redirect:/web/accounts/" + created.accountNumber();
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("accountTypes", AccountType.values());
            model.addAttribute("customers", customerRepository.findAll(Sort.by("firstName")));
            return "accounts/create";
        }
    }

    @GetMapping("/{accountNumber}")
    public String detail(@PathVariable String accountNumber,
                         @AuthenticationPrincipal UserDetails user,
                         Model model) {
        var maybeCustomer = customerRepository.findByUserUsername(user.getUsername());
        if (maybeCustomer.isPresent() && !accountRepository.existsByCustomerIdAndAccountNumber(
                maybeCustomer.get().getId(), accountNumber)) {
            return "redirect:/web/accounts";
        }
        model.addAttribute("account", accountService.getByAccountNumber(accountNumber));
        return "accounts/detail";
    }
}

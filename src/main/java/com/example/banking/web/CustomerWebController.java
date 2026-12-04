package com.example.banking.web;

import com.example.banking.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/web/customers")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','TELLER')")
public class CustomerWebController {

    private final CustomerRepository customerRepository;

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        var pageable = PageRequest.of(page, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
        var customers = (q == null || q.isBlank())
            ? customerRepository.findAll(pageable)
            : customerRepository.search(q.trim(), pageable);
        model.addAttribute("customers", customers);
        model.addAttribute("q", q);
        return "customers/list";
    }
}

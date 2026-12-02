package org.isln.bank.ui.controller;

import java.time.LocalDate;
import java.util.List;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;

import org.isln.account.model.AccountDto;
import org.isln.account.model.PublicAccountDto;
import org.isln.bank.ui.controller.dto.AccountShort;
import org.isln.bank.ui.controller.dto.CashAction;
import org.isln.bank.ui.service.BankFacade;
import org.isln.bank.ui.service.DataConverter;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class MainController {
    private final BankFacade bankFacade;
    private final DataConverter dataConverter;

    @GetMapping
    public String index() {
        return "redirect:/account";
    }

    @GetMapping("/account")
    public String getAccount(Model model) {
        AccountDto account = bankFacade.getCurrentUser();
        List<PublicAccountDto> accounts = bankFacade.findAll();
        fillModel(
                model,
                account,
                accounts.stream().map(a -> new AccountShort(a.getLogin(), a.getFirstName())).toList(),
                null,
                null
        );
        return "main";
    }

    @PostMapping("/account")
    public String editAccount(
            Model model,
            @RequestParam("name") String name,
            @RequestParam("birthdate") LocalDate birthdate
    ) {
        AccountDto account = bankFacade.updateDetails(name, birthdate);
        fillModel(model, account);
        return "main";
    }

    @PostMapping("/cash")
    public String editCash(
            Model model,
            @RequestParam("value") long value,
            @RequestParam("action") CashAction action
    ) {
        AccountDto account = bankFacade.editCash(value, action);
        fillModel(model, account);
        return "main";
    }

    @PostMapping("/transfer")
    public String transfer(
            Model model,
            @RequestParam("value") long value,
            @RequestParam("login") String login
    ) {
        AccountDto account = bankFacade.transfer(value, login);
        fillModel(model, account);
        return "main";
    }

    private void fillModel(
            Model model,
            AccountDto account,
            List<AccountShort> accounts,
            @Nullable List<String> errors,
            @Nullable String info
    ) {
        if (account != null) {
            model.addAttribute("name", account.getFirstName());
            model.addAttribute("birthdate", dataConverter.format(account.getBirthdate()));
            model.addAttribute("sum", account.getBalance());
        }
        if (accounts != null) {
            model.addAttribute("accounts", accounts);
        }
        model.addAttribute("errors", errors);
        model.addAttribute("info", info);
    }

    private void fillModel(Model model, AccountDto account) {
        fillModel(model, account, null, null, null);
    }
}

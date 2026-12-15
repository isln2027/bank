package org.isln.bank.ui.controller;

import java.time.LocalDate;
import java.util.List;

import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.isln.account.model.AccountDto;
import org.isln.account.model.PublicAccountDto;
import org.isln.bank.ui.controller.dto.AccountShort;
import org.isln.bank.ui.controller.dto.CashAction;
import org.isln.bank.ui.exception.AccountServiceException;
import org.isln.bank.ui.exception.CashServiceException;
import org.isln.bank.ui.exception.InsufficientFundsException;
import org.isln.bank.ui.exception.InvalidAmountException;
import org.isln.bank.ui.exception.InvalidRecipientException;
import org.isln.bank.ui.exception.TransferServiceException;
import org.isln.bank.ui.service.BankFacade;
import org.isln.bank.ui.service.DataConverter;
import org.isln.bank.ui.service.user.UserDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@Controller
@RequiredArgsConstructor
public class MainController {
    private final BankFacade bankFacade;
    private final DataConverter dataConverter;
    private final UserDataService userDataService;

    @GetMapping
    public String index(Model model) {
        if (userDataService.getCurrentUser() == null) {
            fillModel(model, null, null, null, null);
            return "main";
        }
        return "redirect:/account";
    }

    @GetMapping("/account")
    public String getAccount(Model model) {
        loadData(model);
        return "main";
    }

    @PostMapping("/account")
    public String editAccount(
            @RequestParam("name") String name,
            @RequestParam("birthdate") LocalDate birthdate
    ) {
        bankFacade.updateDetails(name, birthdate);
        return "redirect:/account";
    }

    @PostMapping("/cash")
    public String editCash(
            @RequestParam("value") long value,
            @RequestParam("action") CashAction action
    ) {
        bankFacade.editCash(value, action);
        return "redirect:/account";
    }

    @PostMapping("/transfer")
    public String transfer(
            @RequestParam("value") long value,
            @RequestParam("login") String login
    ) {
        bankFacade.transfer(value, login);
        return "redirect:/account";
    }

    private void fillModel(
            Model model,
            AccountDto account,
            List<AccountShort> accounts,
            @Nullable List<String> errors,
            @Nullable String info
    ) {
        model.addAttribute("login", userDataService.getCurrentUser());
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

    private void loadData(Model model) {
        String login = userDataService.getCurrentUser();
        if (login == null) {
            fillModel(model, null, null, null, null);
        } else {

            AccountDto account = bankFacade.getByLogin(login);
            List<PublicAccountDto> accounts = bankFacade.findAll();
            fillModel(
                    model,
                    account,
                    accounts.stream().map(a -> new AccountShort(a.getLogin(), a.getFirstName())).toList(),
                    null,
                    null
            );
        }
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public String handle(InsufficientFundsException error, Model model) {
        log.warn("Service error", error);
        loadData(model);
        model.addAttribute("errors", "Недостаточно средств для совершения операции");
        return "main";
    }

    @ExceptionHandler(CashServiceException.class)
    public String handle(CashServiceException error, Model model) {
        log.warn("Service error", error);
        loadData(model);
        model.addAttribute("errors", "Ошибка сервиса обработки наличных");
        return "main";
    }

    @ExceptionHandler(TransferServiceException.class)
    public String handle(TransferServiceException error, Model model) {
        log.warn("Service error", error);
        loadData(model);
        model.addAttribute("errors", "Ошибка сервиса переводов");
        return "main";
    }

    @ExceptionHandler(AccountServiceException.class)
    public String handle(AccountServiceException error, Model model) {
        log.warn("Service error", error);
        model.addAttribute("errors", "Аккаунт недоступен");
        return "main";
    }

    @ExceptionHandler(InvalidRecipientException.class)
    public String handle(InvalidRecipientException error, Model model) {
        log.warn("Service error", error);
        model.addAttribute("errors", "Нельзя сделать перевод себе");
        return "main";
    }


    @ExceptionHandler(InvalidAmountException.class)
    public String handle(InvalidAmountException error, Model model) {
        log.warn("Service error", error);
        model.addAttribute("errors", "Сумма должна быть положительной");
        return "main";
    }
}

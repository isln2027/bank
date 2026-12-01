package org.isln.bank.ui.exception;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String login)  {
        super("Account with id <%s> not found".formatted(login));
    }

    
}

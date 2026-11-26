package org.isln.account.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountDto {
    private Long id;
    private String login;
    private String firstName;
    private String secondName;
    private BigDecimal balance;
}

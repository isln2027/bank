package org.isln.cash.client.account;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BalanceUpdateDto {
    private Long id;
    private BigDecimal delta;
}

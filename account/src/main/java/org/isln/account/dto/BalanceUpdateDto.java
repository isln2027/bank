package org.isln.account.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BalanceUpdateDto {
    private Long id;
    private BigDecimal delta;
}

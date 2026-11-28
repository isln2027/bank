package org.isln.transfer.client;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BalanceUpdateDto {
    private Long id;
    private BigDecimal delta;
}

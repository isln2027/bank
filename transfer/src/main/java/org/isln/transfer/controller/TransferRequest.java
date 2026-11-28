package org.isln.transfer.controller;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransferRequest {
    private Long from;
    private Long to;
    private BigDecimal amount;
}

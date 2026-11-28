package org.isln.cash.controller;

import java.math.BigDecimal;

public record CashActionRequest(Long id, BigDecimal amount, CashAction action) {
}
package org.isln.cash.controller;

public record CashActionRequest(String login, Long amount, CashAction action) {
}
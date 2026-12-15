package org.isln.account.unit;

import java.math.BigDecimal;

import org.isln.account.exception.InsufficientFundsException;
import org.isln.account.model.Account;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class BalanceManagementTest {

    @Test
    public void balanceIncreasedTest() {
        Account account = new Account();
        account.setBalance(100L);
        long delta = 5L;

        account.updateBalance(delta);

        assertThat(account.getBalance().compareTo(105L)).isEqualTo(0);
    }

    @Test
    public void balanceDecreasedTest() {
        Account account = new Account();
        account.setBalance(100L);
        long delta = -5L;

        account.updateBalance(delta);

        assertThat(account.getBalance().compareTo(95L)).isEqualTo(0);
    }


    @Test
    public void balanceNotDecreasedWhenInsufficientFundsTest() {
        Account account = new Account();
        account.setBalance(100L);
        long delta = -500L;

        assertThatThrownBy(() -> account.updateBalance(delta)).isInstanceOf(InsufficientFundsException.class);

        assertThat(account.getBalance().compareTo(100L)).isEqualTo(0);
    }
}

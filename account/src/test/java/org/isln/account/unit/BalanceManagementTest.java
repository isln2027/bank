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
        account.setBalance(new BigDecimal(100));
        int delta = 5;

        account.updateBalance(new BigDecimal(delta));

        assertThat(account.getBalance().compareTo(new BigDecimal(105))).isEqualTo(0);
    }

    @Test
    public void balanceDecreasedTest() {
        Account account = new Account();
        account.setBalance(new BigDecimal(100));
        int delta = -5;

        account.updateBalance(new BigDecimal(delta));

        assertThat(account.getBalance().compareTo(new BigDecimal(95))).isEqualTo(0);
    }


    @Test
    public void balanceNotDecreasedWhenInsufficientFundsTest() {
        Account account = new Account();
        account.setBalance(new BigDecimal(100));
        int delta = -500;

        assertThatThrownBy(() -> account.updateBalance(new BigDecimal(delta))).isInstanceOf(InsufficientFundsException.class);

        assertThat(account.getBalance().compareTo(new BigDecimal(100))).isEqualTo(0);
    }
}

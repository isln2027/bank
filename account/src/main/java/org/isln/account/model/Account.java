package org.isln.account.model;

import java.math.BigDecimal;
import java.nio.BufferOverflowException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import org.isln.account.exception.InsufficientFundsException;


@Entity
@Getter
@Setter
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String login;
    private String firstName;
    private String secondName;
    @Column(precision = 12, scale = 2)
    private BigDecimal balance = new BigDecimal(0);

    public void updateBalance(BigDecimal delta) {
        BigDecimal newBalance = balance.add(delta);
        if (newBalance.compareTo(new BigDecimal(0)) < 0) {
            throw new InsufficientFundsException();
        }
        this.setBalance(newBalance);
    }
}

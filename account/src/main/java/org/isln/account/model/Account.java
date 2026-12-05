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
    private Long balance = 0L;
    private Long birthdate;

    public void updateBalance(Long delta) {
        long newBalance = balance + delta;
        if (newBalance < 0) {
            throw new InsufficientFundsException();
        }
        this.setBalance(newBalance);
    }
}

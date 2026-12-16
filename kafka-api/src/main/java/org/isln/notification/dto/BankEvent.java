package org.isln.notification.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankEvent {
    private String recipient;
    private String message;
}
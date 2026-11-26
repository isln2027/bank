package org.isln.account.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountUpdateDto {
    private Long id;
    private String firstName;
    private String secondName;
}

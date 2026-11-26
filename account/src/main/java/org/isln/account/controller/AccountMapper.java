package org.isln.account.controller;

import org.isln.account.dto.AccountDto;
import org.isln.account.dto.AccountUpdateDto;
import org.isln.account.dto.PublicAccountDto;
import org.isln.account.model.Account;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AccountMapper {
    AccountDto map(Account account);

    PublicAccountDto mapToPublic(Account account);

    Account map(AccountUpdateDto dto);
}

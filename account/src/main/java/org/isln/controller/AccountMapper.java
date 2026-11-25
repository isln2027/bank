package org.isln.controller;

import org.isln.dto.AccountDto;
import org.isln.dto.AccountUpdateDto;
import org.isln.dto.PublicAccountDto;
import org.isln.model.Account;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AccountMapper {
    AccountDto map(Account account);

    PublicAccountDto mapToPublic(Account account);

    Account map(AccountUpdateDto dto);
}

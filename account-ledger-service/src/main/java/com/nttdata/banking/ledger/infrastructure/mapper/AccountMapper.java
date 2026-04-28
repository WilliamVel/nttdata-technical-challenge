package com.nttdata.banking.ledger.infrastructure.mapper;

import com.nttdata.banking.ledger.application.dto.AccountRequest;
import com.nttdata.banking.ledger.application.dto.AccountResponse;
import com.nttdata.banking.ledger.domain.model.Account;
import com.nttdata.banking.ledger.domain.model.AccountType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "availableBalance", ignore = true)
    @Mapping(target = "accountType", source = "accountType")
    Account toEntity(AccountRequest request);

    @Mapping(target = "accountType", expression = "java(account.getAccountType().name())")
    AccountResponse toResponse(Account account);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "availableBalance", ignore = true)
    @Mapping(target = "accountType", source = "accountType")
    void updateEntity(AccountRequest request, @MappingTarget Account account);

    default AccountType mapAccountType(AccountRequest.AccountTypeEnum typeEnum) {
        return typeEnum != null ? AccountType.valueOf(typeEnum.name()) : null;
    }
}

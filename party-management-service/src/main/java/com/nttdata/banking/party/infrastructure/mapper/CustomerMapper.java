package com.nttdata.banking.party.infrastructure.mapper;

import com.nttdata.banking.party.application.dto.CustomerRequest;
import com.nttdata.banking.party.application.dto.CustomerResponse;
import com.nttdata.banking.party.domain.model.Customer;
import com.nttdata.banking.party.domain.model.Gender;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gender", source = "gender")
    Customer toEntity(CustomerRequest request);

    @Mapping(target = "gender", expression = "java(customer.getGender().name())")
    CustomerResponse toResponse(Customer customer);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gender", source = "gender")
    void updateEntity(CustomerRequest request, @MappingTarget Customer customer);

    default Gender mapGender(CustomerRequest.GenderEnum genderEnum) {
        return genderEnum != null ? Gender.valueOf(genderEnum.name()) : null;
    }
}

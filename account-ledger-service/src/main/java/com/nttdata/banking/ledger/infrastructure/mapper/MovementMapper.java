package com.nttdata.banking.ledger.infrastructure.mapper;

import com.nttdata.banking.ledger.application.dto.MovementResponse;
import com.nttdata.banking.ledger.domain.model.Movement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MovementMapper {

    @Mapping(target = "movementType", expression = "java(movement.getMovementType().name())")
    @Mapping(target = "date", expression = "java(movement.getDate().atOffset(java.time.ZoneOffset.UTC))")
    MovementResponse toResponse(Movement movement);
}

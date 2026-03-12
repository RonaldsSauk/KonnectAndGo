package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.Event;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EventMapper {
    EventDto toEventDto(Event event);
}

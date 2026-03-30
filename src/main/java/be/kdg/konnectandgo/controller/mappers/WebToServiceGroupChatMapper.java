package be.kdg.konnectandgo.controller.mappers;

import be.kdg.konnectandgo.controller.api.dto.CreateGroupRequest;
import be.kdg.konnectandgo.service.dto.ServiceTravelGroupDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WebToServiceGroupChatMapper {
     ServiceTravelGroupDto toServiceDto(CreateGroupRequest createGroupRequest);
}

package org.example.morocco_ascendant_platform.mapper;

import org.example.morocco_ascendant_platform.dto.EventDto;
import org.example.morocco_ascendant_platform.model.Event;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EventMapper {

    EventMapper INSTANCE = Mappers.getMapper(EventMapper.class);

    EventDto toEventDto(Event event);
    Event toEventEntity(EventDto eventDto);
    List<EventDto> toEventDtoList(List<Event> events);
}

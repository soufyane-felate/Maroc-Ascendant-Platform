package org.example.morocco_ascendant_platform.service;

import org.example.morocco_ascendant_platform.dto.EventDto;
import org.example.morocco_ascendant_platform.mapper.EventMapper;
import org.example.morocco_ascendant_platform.model.Event;
import org.example.morocco_ascendant_platform.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventMapper eventMapper;

    public EventDto createEvent(EventDto eventDto) {
        Event event = eventMapper.toEventEntity(eventDto);
        Event savedEvent = eventRepository.save(event);
        return eventMapper.toEventDto(savedEvent);
    }

    public List<EventDto> getAllEvents() {
        List<Event> events = eventRepository.findAll();
        return eventMapper.toEventDtoList(events);
    }

    public EventDto getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
        return eventMapper.toEventDto(event);
    }

    public EventDto updateEvent(Long id, EventDto eventDto) {
        Event existingEvent = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));

        existingEvent.setTitle(eventDto.getTitle());
        existingEvent.setDescription(eventDto.getDescription());
        existingEvent.setEventDate(eventDto.getEventDate());
        existingEvent.setLocation(eventDto.getLocation());
        existingEvent.setImageUrl(eventDto.getImageUrl());

        Event updatedEvent = eventRepository.save(existingEvent);
        return eventMapper.toEventDto(updatedEvent);
    }

    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }
}

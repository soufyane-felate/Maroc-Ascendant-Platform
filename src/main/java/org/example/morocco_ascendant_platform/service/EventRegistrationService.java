package org.example.morocco_ascendant_platform.service;

import org.example.morocco_ascendant_platform.model.Event;
import org.example.morocco_ascendant_platform.model.EventRegistration;
import org.example.morocco_ascendant_platform.model.User;
import org.example.morocco_ascendant_platform.repository.EventRepository;
import org.example.morocco_ascendant_platform.repository.EventRegistrationRepository;
import org.example.morocco_ascendant_platform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EventRegistrationService {

    @Autowired
    private EventRegistrationRepository eventRegistrationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Transactional
    public EventRegistration registerUserForEvent(Long userId, Long eventId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));

        if (eventRegistrationRepository.findByUserIdAndEventId(userId, eventId).isPresent()) {
            throw new RuntimeException("User already registered for this event.");
        }

        EventRegistration registration = new EventRegistration();
        registration.setId(new EventRegistration.EventRegistrationId(userId, eventId));
        registration.setUser(user);
        registration.setEvent(event);
        registration.setRegistrationDate(LocalDateTime.now());

        return eventRegistrationRepository.save(registration);
    }

    @Transactional
    public void unregisterUserFromEvent(Long userId, Long eventId) {
        EventRegistration registration = eventRegistrationRepository.findByUserIdAndEventId(userId, eventId)
                .orElseThrow(() -> new RuntimeException("Registration not found for user " + userId + " and event " + eventId));
        eventRegistrationRepository.delete(registration);
    }

    public List<EventRegistration> getRegistrationsForUser(Long userId) {
        return eventRegistrationRepository.findByUserId(userId);
    }

    public List<EventRegistration> getAllRegistrations() {
        return eventRegistrationRepository.findAll();
    }
}

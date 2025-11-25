package org.example.morocco_ascendant_platform.controller;

import org.example.morocco_ascendant_platform.dto.EventDto;
import org.example.morocco_ascendant_platform.dto.EventRegistrationRequest;
import org.example.morocco_ascendant_platform.model.EventRegistration;
import org.example.morocco_ascendant_platform.service.AuditService;
import org.example.morocco_ascendant_platform.service.EventRegistrationService;
import org.example.morocco_ascendant_platform.service.EventService;
import org.example.morocco_ascendant_platform.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    @Autowired
    private EventService eventService;

    @Autowired
    private EventRegistrationService eventRegistrationService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private AuditService auditService;

    @PostMapping(consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR')")
    public ResponseEntity<EventDto> createEvent(@RequestPart("event") EventDto eventDto,
                                                @RequestPart(value = "file", required = false) MultipartFile file) {
        if (file != null && !file.isEmpty()) {
            String fileName = fileStorageService.storeFile(file);
            String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/api/events/downloadFile/")
                    .path(fileName)
                    .toUriString();
            eventDto.setImageUrl(fileDownloadUri);
        }
        EventDto createdEvent = eventService.createEvent(eventDto);
        auditService.logAction("CREATE_EVENT", "Event", createdEvent.getId(), "Event created: " + createdEvent.getTitle());
        return new ResponseEntity<>(createdEvent, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<EventDto>> getAllEvents() {
        List<EventDto> events = eventService.getAllEvents();
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(@PathVariable Long id) {
        EventDto event = eventService.getEventById(id);
        return ResponseEntity.ok(event);
    }

    @PutMapping(value = "/{id}", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR')")
    public ResponseEntity<EventDto> updateEvent(@PathVariable Long id,
                                                @RequestPart("event") EventDto eventDto,
                                                @RequestPart(value = "file", required = false) MultipartFile file) {
        if (file != null && !file.isEmpty()) {
            String fileName = fileStorageService.storeFile(file);
            String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/api/events/downloadFile/")
                    .path(fileName)
                    .toUriString();
            eventDto.setImageUrl(fileDownloadUri);
        }
        EventDto updatedEvent = eventService.updateEvent(id, eventDto);
        auditService.logAction("UPDATE_EVENT", "Event", updatedEvent.getId(), "Event updated: " + updatedEvent.getTitle());
        return ResponseEntity.ok(updatedEvent);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        auditService.logAction("DELETE_EVENT", "Event", id, "Event with ID " + id + " deleted.");
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/register")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR', 'MEMBER')")
    public ResponseEntity<EventRegistration> registerForEvent(@RequestBody EventRegistrationRequest request) {
        EventRegistration registration = eventRegistrationService.registerUserForEvent(request.getUserId(), request.getEventId());
        auditService.logAction("REGISTER_EVENT", "EventRegistration", registration.getId().getUserId(), "User " + request.getUserId() + " registered for event " + request.getEventId());
        return new ResponseEntity<>(registration, HttpStatus.CREATED);
    }

    @DeleteMapping("/unregister")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR', 'MEMBER')")
    public ResponseEntity<Void> unregisterFromEvent(@RequestBody EventRegistrationRequest request) {
        eventRegistrationService.unregisterUserFromEvent(request.getUserId(), request.getEventId());
        auditService.logAction("UNREGISTER_EVENT", "EventRegistration", request.getUserId(), "User " + request.getUserId() + " unregistered from event " + request.getEventId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/registrations/user/{userId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR', 'MEMBER')")
    public ResponseEntity<List<EventRegistration>> getUserRegistrations(@PathVariable Long userId) {
        List<EventRegistration> registrations = eventRegistrationService.getRegistrationsForUser(userId);
        return ResponseEntity.ok(registrations);
    }

    @GetMapping("/registrations")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<EventRegistration>> getAllRegistrations() {
        List<EventRegistration> registrations = eventRegistrationService.getAllRegistrations();
        return ResponseEntity.ok(registrations);
    }

    @GetMapping("/downloadFile/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName, HttpServletRequest request) {
        Path filePath = fileStorageService.loadFileAsResource(fileName);
        Resource resource;
        try {
            resource = new org.springframework.core.io.UrlResource(filePath.toUri());
        } catch (IOException e) {
            throw new RuntimeException("File not found " + fileName, e);
        }

        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException ex) {
        }

        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}

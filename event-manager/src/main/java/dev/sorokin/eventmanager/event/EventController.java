package dev.sorokin.eventmanager.event;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class EventController {
    private static final Logger log = LoggerFactory.getLogger(EventController.class);
    private final EventService eventService;
    private final EventDtoConverter dtoConverter;

    public EventController(EventService eventService, EventDtoConverter dtoConverter) {
        this.eventService = eventService;
        this.dtoConverter = dtoConverter;
    }

    @PostMapping
    public ResponseEntity<EventDto> createEvent(
            @Valid @RequestBody EventCreateRequestDto eventToCreate
    ) {
        log.info("Post request to create event");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dtoConverter.toDto(eventService.createEvent(eventToCreate)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(
            @PathVariable("id") Long eventId
    ) {
        log.info("Delete request to delete event by id={}", eventId);
        eventService.deleteEvent(eventId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> findEvent(
            @PathVariable("id") Long eventId
    ) {
        log.info("Get request to get event by id={}", eventId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(dtoConverter.toDto(eventService.getEventById(eventId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventDto> updateEvent(
            @PathVariable("id") Long eventId,
            @Valid @RequestBody EventUpdateRequestDto eventToUpdate
    ) {
        log.info("Put request to update event by id={}", eventId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(dtoConverter.toDto(eventService.updateEvent(eventId, eventToUpdate)));
    }

    @PostMapping("/search")
    public ResponseEntity<List<EventDto>> searchEvents(
            @Valid @RequestBody EventSearchRequestDto searchRequest
    ) {
        log.info("Post request to search event by filter={}", searchRequest);
        return ResponseEntity.status(HttpStatus.OK)
                .body(eventService.searchEventsByFilter(searchRequest).stream()
                        .map(dtoConverter::toDto)
                        .toList());
    }

    @GetMapping("/my")
    public ResponseEntity<List<EventDto>> findAllMyEvents() {
        log.info("Get request to get all user events");
        return ResponseEntity.status(HttpStatus.OK)
                .body(eventService.getAllMyEvents().stream()
                        .map(dtoConverter::toDto)
                        .toList());
    }
}

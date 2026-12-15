package dev.sorokin.eventmanager.event;

import dev.sorokin.eventmanager.location.LocationService;
import dev.sorokin.eventmanager.user.UserDomain;
import dev.sorokin.eventmanager.user.UserRole;
import dev.sorokin.eventmanager.user.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventService {
    private static final Logger log = LoggerFactory.getLogger(EventService.class);
    private final EventRepository eventRepository;
    private final EventEntityConverter entityConverter;
    private final EventDtoConverter dtoConverter;
    private final UserService userService;
    private final LocationService locationService;

    public EventService(EventRepository eventRepository, EventEntityConverter entityConverter, EventDtoConverter dtoConverter, UserService userService, LocationService locationService) {
        this.eventRepository = eventRepository;
        this.entityConverter = entityConverter;
        this.dtoConverter = dtoConverter;
        this.userService = userService;
        this.locationService = locationService;
    }

    public EventDomain createEvent(EventCreateRequestDto eventToCreate) {
        var eventOwner = userService.getCurrentUser();
        var eventToSave = dtoConverter.toDomain(eventToCreate, eventOwner.id());

        validateLocationCapacity(eventToSave.maxPlaces(), eventToSave.locationId());

        var savedEvent = eventRepository.save(entityConverter.toEntity(eventToSave));
        log.info("Created event with id={}", savedEvent.getId());
        return entityConverter.toDomain(savedEvent);
    }

    @Transactional
    public void deleteEvent(Long eventId) {
        var eventEntity = eventRepository.findById(eventId).orElseThrow(
                () -> new EntityNotFoundException("No found event by id=%s".formatted(eventId)));
        var event = entityConverter.toDomain(eventEntity);
        var user = userService.getCurrentUser();

        if (!canModify(user, event)) {
            throw new AccessDeniedException("The action is prohibited. Event can be deleted only by owner or admin");
        }
        if (!event.status().equals(EventStatus.WAIT_START)) {
            throw new IllegalArgumentException("Cannot cancel event with status=%s".formatted(event.status()));
        }

        eventEntity.setStatus(EventStatus.CANCELLED);
        eventRepository.save(eventEntity);
        log.info("Cancelled event with id={}", eventId);
    }

    @Transactional
    public EventDomain updateEvent(Long eventId, EventUpdateRequestDto eventToUpdate) {
        var eventEntity = eventRepository.findById(eventId).orElseThrow(
                () -> new EntityNotFoundException("No found event by id=%s".formatted(eventId)));
        var event = entityConverter.toDomain(eventEntity);
        var user = userService.getCurrentUser();

        if (!canModify(user, event)) {
            throw new AccessDeniedException("The action is prohibited. Event can be updated only by owner or admin");
        }
        if (!event.status().equals(EventStatus.WAIT_START)) {
            throw new IllegalArgumentException("Cannot update event with status=%s".formatted(event.status()));
        }

        var updatedMaxPlaces = eventToUpdate.maxPlaces() != null ?
                eventToUpdate.maxPlaces() : event.maxPlaces();

        var updatedLocationId = eventToUpdate.locationId() != null ?
                eventToUpdate.locationId() : event.locationId();

        if (updatedMaxPlaces < event.occupiedPlaces()) {
            throw new IllegalArgumentException(
                    "Max places=%s cannot be less than occupied places=%s".formatted(
                            updatedMaxPlaces, event.occupiedPlaces())
            );
        }
        validateLocationCapacity(updatedMaxPlaces, updatedLocationId);

        if (eventToUpdate.name() != null) {
            eventEntity.setName(eventToUpdate.name());
        }
        if (eventToUpdate.maxPlaces() != null) {
            eventEntity.setMaxPlaces(eventToUpdate.maxPlaces());
        }
        if (eventToUpdate.date() != null) {
            eventEntity.setDate(eventToUpdate.date());
        }
        if (eventToUpdate.cost() != null) {
            eventEntity.setCost(eventToUpdate.cost());
        }
        if (eventToUpdate.duration() != null) {
            eventEntity.setDuration(eventToUpdate.duration());
        }
        if (eventToUpdate.locationId() != null) {
            eventEntity.setLocationId(eventToUpdate.locationId());
        }

        var updatedEvent = eventRepository.save(eventEntity);
        log.info("Updated event with id={}", eventId);
        return entityConverter.toDomain(updatedEvent);
    }

    public EventDomain getEventById(Long eventId) {
        var eventEntity = eventRepository.findById(eventId).orElseThrow(
                () -> new EntityNotFoundException("No found event by id=%s".formatted(eventId)));
        log.info("Got event with id={}", eventId);
        return entityConverter.toDomain(eventEntity);
    }

    public List<EventDomain> searchEventsByFilter(EventSearchRequestDto searchRequest) {
        var events = eventRepository.searchByFilter(
                        searchRequest.name(),
                        searchRequest.placesMin(),
                        searchRequest.placesMax(),
                        searchRequest.dateStartAfter(),
                        searchRequest.dateStartBefore(),
                        searchRequest.costMin(),
                        searchRequest.costMax(),
                        searchRequest.durationMin(),
                        searchRequest.durationMax(),
                        searchRequest.locationId(),
                        searchRequest.eventStatus()
                )
                .stream()
                .map(entityConverter::toDomain)
                .toList();
        log.info("Found {} events by filter", events.size());
        return events;
    }

    public List<EventDomain> getAllMyEvents() {
        var user = userService.getCurrentUser();
        var events = eventRepository.findAllByOwnerId(user.id()).stream()
                .map(entityConverter::toDomain)
                .toList();
        log.info("Got {} events for userId={}", events.size(), user.id());
        return events;
    }

    private boolean canModify(UserDomain user, EventDomain event) {
        return user.role() == UserRole.ADMIN || event.ownerId().equals(user.id());
    }

    private void validateLocationCapacity(Integer maxPlaces, Long locationId) {
        var location = locationService.getLocationById(locationId);
        if (maxPlaces > location.capacity()) {
            throw new IllegalArgumentException("Max places=%s exceeds location capacity=%s".formatted(
                    maxPlaces, location.capacity()
            ));
        }
    }
}

package dev.sorokin.eventmanager.registration;

import dev.sorokin.eventmanager.event.EventDomain;
import dev.sorokin.eventmanager.event.EventEntityConverter;
import dev.sorokin.eventmanager.event.EventRepository;
import dev.sorokin.eventmanager.event.EventStatus;
import dev.sorokin.eventmanager.user.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RegistrationService {
    private static final Logger log = LoggerFactory.getLogger(RegistrationService.class);
    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserService userService;
    private final EventEntityConverter eventEntityConverter;

    public RegistrationService(RegistrationRepository registrationRepository, EventRepository eventRepository, UserService userService, EventEntityConverter entityConverter) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userService = userService;
        this.eventEntityConverter = entityConverter;
    }

    @Transactional
    public void register(Long eventId) {
        var event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("No found event by id=%s".formatted(eventId)));
        var user = userService.getCurrentUser();

        if (!event.getStatus().equals(EventStatus.WAIT_START)) {
            throw new IllegalArgumentException("Cannot register for event with status=%s".formatted(event.getStatus()));
        }
        if (event.getOccupiedPlaces() >= event.getMaxPlaces()) {
            throw new IllegalArgumentException("No free places available for event with id=%s".formatted(eventId));
        }
        if (registrationRepository.existsByEventIdAndUserId(eventId, user.id())) {
            throw new IllegalArgumentException("User with id=%s is already registered for event with id=%s".formatted(user.id(), eventId));
        }

        event.setOccupiedPlaces(event.getOccupiedPlaces() + 1);
        var registrationToSave = new RegistrationEntity(
                null,
                event,
                user.id(),
                LocalDateTime.now()
        );

        eventRepository.save(event);
        registrationRepository.save(registrationToSave);

        log.info("Registered userId={} for eventId={}", user.id(), eventId);
    }

    @Transactional
    public void cancelRegistration(Long eventId) {
        var event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("No found event by id=%s".formatted(eventId)));
        var user = userService.getCurrentUser();

        if (!event.getStatus().equals(EventStatus.WAIT_START)) {
            throw new IllegalArgumentException("Cannot cancel registration for event with status=%s".formatted(event.getStatus()));
        }

        var registration = registrationRepository.findByEventIdAndUserId(eventId, user.id())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Registration for event id=%s by user id=%s not found".formatted(eventId, user.id())
                ));

        registrationRepository.delete(registration);
        event.setOccupiedPlaces(event.getOccupiedPlaces() - 1);
        eventRepository.save(event);

        log.info("Cancelled registration for user by id={} for event by id={}", user.id(), eventId);
    }


    public List<EventDomain> getAllMyEvents() {
        var user = userService.getCurrentUser();
        var events = registrationRepository.findAllEventsByUserId(user.id()).stream()
                .map(eventEntityConverter::toDomain)
                .toList();
        log.info("Got {} events for userId={}", events.size(), user.id());
        return events;
    }
}

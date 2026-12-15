package dev.sorokin.eventmanager.registration;

import dev.sorokin.eventmanager.event.EventDto;
import dev.sorokin.eventmanager.event.EventDtoConverter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events/registrations")
public class RegistrationController {
    private final RegistrationService registrationService;
    private final EventDtoConverter eventDtoConverter;

    public RegistrationController(RegistrationService registrationService, EventDtoConverter eventDtoConverter) {
        this.registrationService = registrationService;
        this.eventDtoConverter = eventDtoConverter;
    }

    @PostMapping("/{id}")
    public ResponseEntity<Void> registerOnEvent(
            @PathVariable("id") Long eventId
    ) {
        registrationService.register(eventId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping("/cancel/{id}")
    public ResponseEntity<Void> cancelRegistration(
            @PathVariable("id") Long eventId
    ) {
        registrationService.cancelRegistration(eventId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<EventDto>> findAllMyEvents() {
        return ResponseEntity.status(HttpStatus.OK).body(
                registrationService.getAllMyEvents().stream()
                        .map(eventDtoConverter::toDto)
                        .toList()
        );
    }
}

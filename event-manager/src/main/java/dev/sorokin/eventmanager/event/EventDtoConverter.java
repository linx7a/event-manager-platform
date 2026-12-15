package dev.sorokin.eventmanager.event;

import org.springframework.stereotype.Component;

@Component
public class EventDtoConverter {
    public EventDomain toDomain(EventDto event) {
        return new EventDomain(
                event.id(),
                event.name(),
                event.ownerId(),
                event.maxPlaces(),
                event.occupiedPlaces(),
                event.date(),
                event.cost(),
                event.duration(),
                event.locationId(),
                event.status()
        );
    }

    public EventDomain toDomain(EventCreateRequestDto event, Long ownerId) {
        return new EventDomain(
                null,
                event.name(),
                ownerId,
                event.maxPlaces(),
                0,
                event.date(),
                event.cost(),
                event.duration(),
                event.locationId(),
                EventStatus.WAIT_START
        );
    }

    public EventDto toDto(EventDomain event) {
        return new EventDto(
                event.id(),
                event.name(),
                event.ownerId(),
                event.maxPlaces(),
                event.occupiedPlaces(),
                event.date(),
                event.cost(),
                event.duration(),
                event.locationId(),
                event.status()
        );
    }
}

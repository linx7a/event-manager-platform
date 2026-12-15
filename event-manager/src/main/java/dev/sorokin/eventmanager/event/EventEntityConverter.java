package dev.sorokin.eventmanager.event;

import org.springframework.stereotype.Component;

@Component
public class EventEntityConverter {
    public EventDomain toDomain(EventEntity event) {
        return new EventDomain(
                event.getId(),
                event.getName(),
                event.getOwnerId(),
                event.getMaxPlaces(),
                event.getOccupiedPlaces(),
                event.getDate(),
                event.getCost(),
                event.getDuration(),
                event.getLocationId(),
                event.getStatus()
        );
    }

    public EventEntity toEntity(EventDomain event) {
        return new EventEntity(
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

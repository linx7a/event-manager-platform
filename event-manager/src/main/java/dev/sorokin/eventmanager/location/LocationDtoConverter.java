package dev.sorokin.eventmanager.location;

import org.springframework.stereotype.Component;

@Component
public class LocationDtoConverter {
    public LocationDto toDto(LocationDomain location) {
        return new LocationDto(
                location.id(),
                location.name(),
                location.address(),
                location.capacity(),
                location.description()
        );
    }

    public LocationDomain toDomain(LocationDto location) {
        return new LocationDomain(
                location.id(),
                location.name(),
                location.address(),
                location.capacity(),
                location.description()
        );
    }
}

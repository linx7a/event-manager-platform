package dev.sorokin.eventmanager.location;

import org.springframework.stereotype.Component;

@Component
public class LocationEntityConverter {
    public LocationEntity toEntity(LocationDomain location) {
        return new LocationEntity(
                location.id(),
                location.name(),
                location.address(),
                location.capacity(),
                location.description()
        );
    }

    public LocationDomain toDomain(LocationEntity location) {
        return new LocationDomain(
                location.getId(),
                location.getName(),
                location.getAddress(),
                location.getCapacity(),
                location.getDescription()
        );
    }
}

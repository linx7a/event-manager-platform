package dev.sorokin.eventmanager.location;

import dev.sorokin.eventmanager.event.EventRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationService {
    private static final Logger log = LoggerFactory.getLogger(LocationService.class);
    private final LocationRepository locationRepository;
    private final LocationEntityConverter locationEntityConverter;
    private final EventRepository eventRepository;

    public LocationService(LocationRepository locationRepository, LocationEntityConverter locationEntityConverter, EventRepository eventRepository) {
        this.locationRepository = locationRepository;
        this.locationEntityConverter = locationEntityConverter;
        this.eventRepository = eventRepository;
    }

    public List<LocationDomain> getAllLocations() {
        var allLocationsList = locationRepository.findAll().stream()
                .map(locationEntityConverter::toDomain)
                .toList();
        log.info("Found {} locations", allLocationsList.size());
        return allLocationsList;
    }

    public LocationDomain createLocation(LocationDomain location) {
        var locationEntity = locationEntityConverter.toEntity(location);
        var savedLocationEntity = locationRepository.save(locationEntity);
        log.info("LocationDomain created with id={}", savedLocationEntity.getId());
        return locationEntityConverter.toDomain(savedLocationEntity);
    }

    public LocationDomain getLocationById(Long id) {
        var locationEntity = locationRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No found location by id=%s".formatted(id)));
        log.info("Found location by id={}", id);
        return locationEntityConverter.toDomain(locationEntity);
    }

    public void deleteLocationById(Long id) {
        if (!locationRepository.existsById(id)) {
            throw new EntityNotFoundException("No found location by id=%s".formatted(id));
        }
        if (eventRepository.existsByLocationId(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete location with id=%s while it has events".formatted(id)
            );
        }
        log.info("Delete location by id={}", id);
        locationRepository.deleteById(id);
    }

    public LocationDomain updateLocation(Long id, LocationDomain locationToUpdate) {
        var locationEntity = locationRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No found location by id=%s".formatted(id)));
        if (locationToUpdate.capacity() < locationEntity.getCapacity()
                && eventRepository.existsByLocationIdAndMaxPlacesGreaterThan(id, locationToUpdate.capacity())) {
            throw new IllegalArgumentException(
                    "Cannot reduce location capacity to %s while existing events require more places"
                            .formatted(locationToUpdate.capacity())
            );
        }
        var updatedLocationEntity = locationRepository.save(
                new LocationEntity(
                        locationEntity.getId(),
                        locationToUpdate.name(),
                        locationToUpdate.address(),
                        locationToUpdate.capacity(),
                        locationToUpdate.description()
                )
        );
        log.info("Update location with id={}", id);
        return locationEntityConverter.toDomain(updatedLocationEntity);
    }
}

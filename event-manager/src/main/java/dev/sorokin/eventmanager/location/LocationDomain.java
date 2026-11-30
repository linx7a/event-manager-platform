package dev.sorokin.eventmanager.location;

public record LocationDomain(
        Long id,
        String name,
        String address,
        Integer capacity,
        String description
) {
}

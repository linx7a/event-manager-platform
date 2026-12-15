package dev.sorokin.eventmanager.event;

import jakarta.validation.constraints.Min;

import java.time.LocalDateTime;

public record EventSearchRequestDto(
        String name,
        @Min(1)
        Integer placesMin,
        @Min(1)
        Integer placesMax,
        LocalDateTime dateStartAfter,
        LocalDateTime dateStartBefore,
        @Min(1)
        Integer costMin,
        @Min(1)
        Integer costMax,
        @Min(30)
        Integer durationMin,
        @Min(30)
        Integer durationMax,
        Long locationId,
        EventStatus eventStatus
) {
}

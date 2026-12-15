package dev.sorokin.eventmanager.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<EventEntity, Long> {
    List<EventEntity> findAllByOwnerId(Long ownerId);

    @Query("""
            SELECT e FROM EventEntity e
            WHERE (cast(:name as string) IS NULL OR e.name = :name)
              AND (cast(:placesMin as integer) IS NULL OR e.maxPlaces >= :placesMin)
              AND (cast(:placesMax as integer) IS NULL OR e.maxPlaces <= :placesMax)
              AND (cast(:dateStartAfter as timestamp) IS NULL OR e.date >= :dateStartAfter)
              AND (cast(:dateStartBefore as timestamp) IS NULL OR e.date <= :dateStartBefore)
              AND (cast(:costMin as integer) IS NULL OR e.cost >= :costMin)
              AND (cast(:costMax as integer) IS NULL OR e.cost <= :costMax)
              AND (cast(:durationMin as integer) IS NULL OR e.duration >= :durationMin)
              AND (cast(:durationMax as integer) IS NULL OR e.duration <= :durationMax)
              AND (cast(:locationId as long) IS NULL OR e.locationId = :locationId)
              AND (cast(:eventStatus as string) IS NULL OR e.status = :eventStatus)
            """)
    List<EventEntity> searchByFilter(
            @Param("name") String name,
            @Param("placesMin") Integer placesMin,
            @Param("placesMax") Integer placesMax,
            @Param("dateStartAfter") LocalDateTime dateStartAfter,
            @Param("dateStartBefore") LocalDateTime dateStartBefore,
            @Param("costMin") Integer costMin,
            @Param("costMax") Integer costMax,
            @Param("durationMin") Integer durationMin,
            @Param("durationMax") Integer durationMax,
            @Param("locationId") Long locationId,
            @Param("eventStatus") EventStatus eventStatus
    );

    List<EventEntity> findAllByStatusAndDateLessThanEqual(EventStatus status, LocalDateTime now);

    @Query(value = """
            SELECT * FROM events
            WHERE status IN ('WAIT_START', 'STARTED')
              AND start_at + (duration_minutes * INTERVAL '1 minute') <= :now
            """, nativeQuery = true)
    List<EventEntity> findAllEventsToFinish(@Param("now") LocalDateTime now);

    boolean existsByLocationId(Long locationId);
    boolean existsByLocationIdAndMaxPlacesGreaterThan(Long locationId, Integer capacity);
}


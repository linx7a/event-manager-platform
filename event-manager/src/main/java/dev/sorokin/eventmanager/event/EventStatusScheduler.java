package dev.sorokin.eventmanager.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class EventStatusScheduler {
    private static final Logger log = LoggerFactory.getLogger(EventStatusScheduler.class);
    private final EventRepository eventRepository;

    public EventStatusScheduler(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Scheduled(fixedRateString = "${event.scheduler.rate-ms:10000}")
    @Transactional
    public void updateEventStatus() {
        var eventsToStart = eventRepository.findAllByStatusAndDateLessThanEqual(EventStatus.WAIT_START, LocalDateTime.now());
        eventsToStart.forEach(event -> event.setStatus(EventStatus.STARTED));
        eventRepository.saveAll(eventsToStart);

        var eventsToFinish = eventRepository.findAllEventsToFinish(LocalDateTime.now());
        eventsToFinish.forEach(event -> event.setStatus(EventStatus.FINISHED));
        eventRepository.saveAll(eventsToFinish);

        if (!eventsToStart.isEmpty() || !eventsToFinish.isEmpty()) {
            log.info(
                    "Scheduler updated events: started={}, finished={}",
                    eventsToStart.size(),
                    eventsToFinish.size()
            );
        }
    }
}

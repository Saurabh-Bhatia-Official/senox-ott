package com.senox.ott.catalog;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class ScheduledPublisherTask {

    private final ContentTitleRepository contentRepository;

    public ScheduledPublisherTask(ContentTitleRepository contentRepository) {
        this.contentRepository = contentRepository;
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void publishApprovedScheduledTitles() {
        Instant now = Instant.now();
        List<ContentTitle> ready = contentRepository.findByStatusAndScheduledPublishAtLessThanEqual("APPROVED", now);
        for (ContentTitle title : ready) {
            title.setStatus("PUBLISHED");
            title.setPublishedAt(now);
            contentRepository.save(title);
        }
    }
}

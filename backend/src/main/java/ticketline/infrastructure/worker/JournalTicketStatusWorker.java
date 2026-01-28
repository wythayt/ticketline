package ticketline.infrastructure.worker;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ticketline.application.JournalService;

@Component
public class JournalTicketStatusWorker {

    private final JournalService journalService;

    public JournalTicketStatusWorker(JournalService journalService) {
        this.journalService = journalService;
    }


    @Scheduled(cron = "0 0 0 * * *") // Run daily at 00:00
    //@Scheduled(fixedRate = 10000) // for tests every 10 seconds
    public void run() {
        journalService.refreshTicketStatuses();
    }

}

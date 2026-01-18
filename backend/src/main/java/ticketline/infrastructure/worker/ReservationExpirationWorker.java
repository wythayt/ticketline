package ticketline.infrastructure.worker;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ticketline.application.ReservationService;

@Component
public class ReservationExpirationWorker {
    private final ReservationService reservationService;

    public ReservationExpirationWorker(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Scheduled(fixedRate = 300_000)
    public void run() {
        reservationService.checkReservationsExpiration();
    }
}

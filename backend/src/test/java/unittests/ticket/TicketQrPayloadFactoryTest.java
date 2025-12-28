package unittests.ticket;

import org.junit.jupiter.api.Test;
import ticketline.api.dto.TicketQrPayloadDto;
import ticketline.application.ticket.TicketQrPayloadFactory;
import ticketline.infrastructure.Types.VenueType;

import static org.assertj.core.api.Assertions.assertThat;

class TicketQrPayloadFactoryTest {

    private final TicketQrPayloadFactory factory = new TicketQrPayloadFactory();

    @Test
    void forSeated_builds_payload_with_row_and_seat_and_display() {
        TicketQrPayloadDto dto = factory.forSeated(10L, 99L, 3, 12);

        assertThat(dto.v).isEqualTo(1);
        assertThat(dto.ticketId).isEqualTo(10L);
        assertThat(dto.performanceId).isEqualTo(99L);
        assertThat(dto.type).isEqualTo(VenueType.SEATED);

        assertThat(dto.row).isEqualTo(3);
        assertThat(dto.seat).isEqualTo(12);
        assertThat(dto.sector).isNull();

        assertThat(dto.display).isEqualTo("Row 3, Seat 12");
    }

    @Test
    void forSector_with_seatNumber_builds_payload_and_display_includes_seat() {
        TicketQrPayloadDto dto = factory.forSector(11L, 100L, "Fan Zone", 7);

        assertThat(dto.ticketId).isEqualTo(11L);
        assertThat(dto.performanceId).isEqualTo(100L);
        assertThat(dto.type).isEqualTo(VenueType.SECTOR);

        assertThat(dto.sector).isEqualTo("Fan Zone");
        assertThat(dto.seat).isEqualTo(7);
        assertThat(dto.row).isNull();

        assertThat(dto.display).isEqualTo("Fan Zone - Seat 7");
    }

    @Test
    void forSector_without_seatNumber_builds_payload_and_display_is_sector_only() {
        TicketQrPayloadDto dto = factory.forSector(11L, 100L, "Fan Zone", null);

        assertThat(dto.type).isEqualTo(VenueType.SECTOR);
        assertThat(dto.sector).isEqualTo("Fan Zone");
        assertThat(dto.seat).isNull();

        assertThat(dto.display).isEqualTo("Fan Zone");
    }

    @Test
    void forStanding_builds_payload_with_display_standing() {
        TicketQrPayloadDto dto = factory.forStanding(12L, 101L);

        assertThat(dto.ticketId).isEqualTo(12L);
        assertThat(dto.performanceId).isEqualTo(101L);
        assertThat(dto.type).isEqualTo(VenueType.STANDING);

        assertThat(dto.row).isNull();
        assertThat(dto.seat).isNull();
        assertThat(dto.sector).isNull();

        assertThat(dto.display).isEqualTo("Standing");
    }
}

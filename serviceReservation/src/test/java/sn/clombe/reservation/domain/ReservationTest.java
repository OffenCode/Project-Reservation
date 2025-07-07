package sn.clombe.reservation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.reservation.domain.ReservationTestSamples.*;
import static sn.clombe.reservation.domain.ZoneTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.clombe.reservation.web.rest.TestUtil;

class ReservationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Reservation.class);
        Reservation reservation1 = getReservationSample1();
        Reservation reservation2 = new Reservation();
        assertThat(reservation1).isNotEqualTo(reservation2);

        reservation2.setId(reservation1.getId());
        assertThat(reservation1).isEqualTo(reservation2);

        reservation2 = getReservationSample2();
        assertThat(reservation1).isNotEqualTo(reservation2);
    }

    @Test
    void zoneTest() {
        Reservation reservation = getReservationRandomSampleGenerator();
        Zone zoneBack = getZoneRandomSampleGenerator();

        reservation.setZone(zoneBack);
        assertThat(reservation.getZone()).isEqualTo(zoneBack);

        reservation.zone(null);
        assertThat(reservation.getZone()).isNull();
    }
}

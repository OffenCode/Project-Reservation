package sn.clombe.reservation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.reservation.domain.CoordonneesTestSamples.*;
import static sn.clombe.reservation.domain.ReservationTestSamples.*;
import static sn.clombe.reservation.domain.ZoneTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.clombe.reservation.web.rest.TestUtil;

class ZoneTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Zone.class);
        Zone zone1 = getZoneSample1();
        Zone zone2 = new Zone();
        assertThat(zone1).isNotEqualTo(zone2);

        zone2.setId(zone1.getId());
        assertThat(zone1).isEqualTo(zone2);

        zone2 = getZoneSample2();
        assertThat(zone1).isNotEqualTo(zone2);
    }

    @Test
    void coordonneesTest() {
        Zone zone = getZoneRandomSampleGenerator();
        Coordonnees coordonneesBack = getCoordonneesRandomSampleGenerator();

        zone.setCoordonnees(coordonneesBack);
        assertThat(zone.getCoordonnees()).isEqualTo(coordonneesBack);

        zone.coordonnees(null);
        assertThat(zone.getCoordonnees()).isNull();
    }

    @Test
    void reservationTest() {
        Zone zone = getZoneRandomSampleGenerator();
        Reservation reservationBack = getReservationRandomSampleGenerator();

        zone.addReservation(reservationBack);
        assertThat(zone.getReservations()).containsOnly(reservationBack);
        assertThat(reservationBack.getZone()).isEqualTo(zone);

        zone.removeReservation(reservationBack);
        assertThat(zone.getReservations()).doesNotContain(reservationBack);
        assertThat(reservationBack.getZone()).isNull();

        zone.reservations(new HashSet<>(Set.of(reservationBack)));
        assertThat(zone.getReservations()).containsOnly(reservationBack);
        assertThat(reservationBack.getZone()).isEqualTo(zone);

        zone.setReservations(new HashSet<>());
        assertThat(zone.getReservations()).doesNotContain(reservationBack);
        assertThat(reservationBack.getZone()).isNull();
    }
}

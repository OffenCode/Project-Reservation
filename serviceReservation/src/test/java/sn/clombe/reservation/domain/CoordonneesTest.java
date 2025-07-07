package sn.clombe.reservation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.reservation.domain.CoordonneesTestSamples.*;
import static sn.clombe.reservation.domain.ZoneTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.clombe.reservation.web.rest.TestUtil;

class CoordonneesTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Coordonnees.class);
        Coordonnees coordonnees1 = getCoordonneesSample1();
        Coordonnees coordonnees2 = new Coordonnees();
        assertThat(coordonnees1).isNotEqualTo(coordonnees2);

        coordonnees2.setId(coordonnees1.getId());
        assertThat(coordonnees1).isEqualTo(coordonnees2);

        coordonnees2 = getCoordonneesSample2();
        assertThat(coordonnees1).isNotEqualTo(coordonnees2);
    }

    @Test
    void zoneTest() {
        Coordonnees coordonnees = getCoordonneesRandomSampleGenerator();
        Zone zoneBack = getZoneRandomSampleGenerator();

        coordonnees.setZone(zoneBack);
        assertThat(coordonnees.getZone()).isEqualTo(zoneBack);
        assertThat(zoneBack.getCoordonnees()).isEqualTo(coordonnees);

        coordonnees.zone(null);
        assertThat(coordonnees.getZone()).isNull();
        assertThat(zoneBack.getCoordonnees()).isNull();
    }
}

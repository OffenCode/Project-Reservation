package sn.clombe.vehicule.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.vehicule.domain.CoordonneesTestSamples.*;
import static sn.clombe.vehicule.domain.VehiculeTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.clombe.vehicule.web.rest.TestUtil;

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
    void vehiculeTest() {
        Coordonnees coordonnees = getCoordonneesRandomSampleGenerator();
        Vehicule vehiculeBack = getVehiculeRandomSampleGenerator();

        coordonnees.setVehicule(vehiculeBack);
        assertThat(coordonnees.getVehicule()).isEqualTo(vehiculeBack);
        assertThat(vehiculeBack.getCoordonneeActuelle()).isEqualTo(coordonnees);

        coordonnees.vehicule(null);
        assertThat(coordonnees.getVehicule()).isNull();
        assertThat(vehiculeBack.getCoordonneeActuelle()).isNull();
    }
}

package sn.clombe.vehicule.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.vehicule.domain.CamionTestSamples.*;
import static sn.clombe.vehicule.domain.CoordonneesTestSamples.*;
import static sn.clombe.vehicule.domain.VehiculeTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.clombe.vehicule.web.rest.TestUtil;

class VehiculeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Vehicule.class);
        Vehicule vehicule1 = getVehiculeSample1();
        Vehicule vehicule2 = new Vehicule();
        assertThat(vehicule1).isNotEqualTo(vehicule2);

        vehicule2.setId(vehicule1.getId());
        assertThat(vehicule1).isEqualTo(vehicule2);

        vehicule2 = getVehiculeSample2();
        assertThat(vehicule1).isNotEqualTo(vehicule2);
    }

    @Test
    void coordonneeActuelleTest() {
        Vehicule vehicule = getVehiculeRandomSampleGenerator();
        Coordonnees coordonneesBack = getCoordonneesRandomSampleGenerator();

        vehicule.setCoordonneeActuelle(coordonneesBack);
        assertThat(vehicule.getCoordonneeActuelle()).isEqualTo(coordonneesBack);

        vehicule.coordonneeActuelle(null);
        assertThat(vehicule.getCoordonneeActuelle()).isNull();
    }

    @Test
    void camionTest() {
        Vehicule vehicule = getVehiculeRandomSampleGenerator();
        Camion camionBack = getCamionRandomSampleGenerator();

        vehicule.setCamion(camionBack);
        assertThat(vehicule.getCamion()).isEqualTo(camionBack);
        assertThat(camionBack.getVehicule()).isEqualTo(vehicule);

        vehicule.camion(null);
        assertThat(vehicule.getCamion()).isNull();
        assertThat(camionBack.getVehicule()).isNull();
    }
}

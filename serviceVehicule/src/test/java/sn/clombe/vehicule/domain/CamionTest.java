package sn.clombe.vehicule.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.vehicule.domain.CamionTestSamples.*;
import static sn.clombe.vehicule.domain.VehiculeTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.clombe.vehicule.web.rest.TestUtil;

class CamionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Camion.class);
        Camion camion1 = getCamionSample1();
        Camion camion2 = new Camion();
        assertThat(camion1).isNotEqualTo(camion2);

        camion2.setId(camion1.getId());
        assertThat(camion1).isEqualTo(camion2);

        camion2 = getCamionSample2();
        assertThat(camion1).isNotEqualTo(camion2);
    }

    @Test
    void vehiculeTest() {
        Camion camion = getCamionRandomSampleGenerator();
        Vehicule vehiculeBack = getVehiculeRandomSampleGenerator();

        camion.setVehicule(vehiculeBack);
        assertThat(camion.getVehicule()).isEqualTo(vehiculeBack);

        camion.vehicule(null);
        assertThat(camion.getVehicule()).isNull();
    }
}

package sn.clombe.gateway.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.gateway.domain.ClientTestSamples.*;
import static sn.clombe.gateway.domain.CoordonneesTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.clombe.gateway.web.rest.TestUtil;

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
    void clientTest() {
        Coordonnees coordonnees = getCoordonneesRandomSampleGenerator();
        Client clientBack = getClientRandomSampleGenerator();

        coordonnees.setClient(clientBack);
        assertThat(coordonnees.getClient()).isEqualTo(clientBack);
        assertThat(clientBack.getCoordonneeActuelle()).isEqualTo(coordonnees);

        coordonnees.client(null);
        assertThat(coordonnees.getClient()).isNull();
        assertThat(clientBack.getCoordonneeActuelle()).isNull();
    }
}

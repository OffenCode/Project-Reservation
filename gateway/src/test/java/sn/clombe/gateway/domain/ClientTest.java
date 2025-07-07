package sn.clombe.gateway.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.gateway.domain.AdminTestSamples.*;
import static sn.clombe.gateway.domain.ClientTestSamples.*;
import static sn.clombe.gateway.domain.CoordonneesTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.clombe.gateway.web.rest.TestUtil;

class ClientTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Client.class);
        Client client1 = getClientSample1();
        Client client2 = new Client();
        assertThat(client1).isNotEqualTo(client2);

        client2.setId(client1.getId());
        assertThat(client1).isEqualTo(client2);

        client2 = getClientSample2();
        assertThat(client1).isNotEqualTo(client2);
    }

    @Test
    void coordonneeActuelleTest() {
        Client client = getClientRandomSampleGenerator();
        Coordonnees coordonneesBack = getCoordonneesRandomSampleGenerator();

        client.setCoordonneeActuelle(coordonneesBack);
        assertThat(client.getCoordonneeActuelle()).isEqualTo(coordonneesBack);

        client.coordonneeActuelle(null);
        assertThat(client.getCoordonneeActuelle()).isNull();
    }

    @Test
    void adminTest() {
        Client client = getClientRandomSampleGenerator();
        Admin adminBack = getAdminRandomSampleGenerator();

        client.setAdmin(adminBack);
        assertThat(client.getAdmin()).isEqualTo(adminBack);

        client.admin(null);
        assertThat(client.getAdmin()).isNull();
    }
}

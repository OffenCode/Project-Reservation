package sn.clombe.gateway.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.gateway.domain.AdminTestSamples.*;
import static sn.clombe.gateway.domain.ClientTestSamples.*;
import static sn.clombe.gateway.domain.ProprietaireTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.clombe.gateway.web.rest.TestUtil;

class AdminTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Admin.class);
        Admin admin1 = getAdminSample1();
        Admin admin2 = new Admin();
        assertThat(admin1).isNotEqualTo(admin2);

        admin2.setId(admin1.getId());
        assertThat(admin1).isEqualTo(admin2);

        admin2 = getAdminSample2();
        assertThat(admin1).isNotEqualTo(admin2);
    }

    @Test
    void proprietairesTest() {
        Admin admin = getAdminRandomSampleGenerator();
        Proprietaire proprietaireBack = getProprietaireRandomSampleGenerator();

        admin.addProprietaires(proprietaireBack);
        assertThat(admin.getProprietaires()).containsOnly(proprietaireBack);
        assertThat(proprietaireBack.getAdmin()).isEqualTo(admin);

        admin.removeProprietaires(proprietaireBack);
        assertThat(admin.getProprietaires()).doesNotContain(proprietaireBack);
        assertThat(proprietaireBack.getAdmin()).isNull();

        admin.proprietaires(new HashSet<>(Set.of(proprietaireBack)));
        assertThat(admin.getProprietaires()).containsOnly(proprietaireBack);
        assertThat(proprietaireBack.getAdmin()).isEqualTo(admin);

        admin.setProprietaires(new HashSet<>());
        assertThat(admin.getProprietaires()).doesNotContain(proprietaireBack);
        assertThat(proprietaireBack.getAdmin()).isNull();
    }

    @Test
    void clientTest() {
        Admin admin = getAdminRandomSampleGenerator();
        Client clientBack = getClientRandomSampleGenerator();

        admin.addClient(clientBack);
        assertThat(admin.getClients()).containsOnly(clientBack);
        assertThat(clientBack.getAdmin()).isEqualTo(admin);

        admin.removeClient(clientBack);
        assertThat(admin.getClients()).doesNotContain(clientBack);
        assertThat(clientBack.getAdmin()).isNull();

        admin.clients(new HashSet<>(Set.of(clientBack)));
        assertThat(admin.getClients()).containsOnly(clientBack);
        assertThat(clientBack.getAdmin()).isEqualTo(admin);

        admin.setClients(new HashSet<>());
        assertThat(admin.getClients()).doesNotContain(clientBack);
        assertThat(clientBack.getAdmin()).isNull();
    }
}

package sn.clombe.gateway.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A Admin.
 */
@Table("admin")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Admin implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @Column("organisation")
    private String organisation;

    @org.springframework.data.annotation.Transient
    private User user;

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "chauffeurs", "admin" }, allowSetters = true)
    private Set<Proprietaire> proprietaires = new HashSet<>();

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "coordonneeActuelle", "admin" }, allowSetters = true)
    private Set<Client> clients = new HashSet<>();

    @Column("user_id")
    private String userId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Admin id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrganisation() {
        return this.organisation;
    }

    public Admin organisation(String organisation) {
        this.setOrganisation(organisation);
        return this;
    }

    public void setOrganisation(String organisation) {
        this.organisation = organisation;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }

    public Admin user(User user) {
        this.setUser(user);
        return this;
    }

    public Set<Proprietaire> getProprietaires() {
        return this.proprietaires;
    }

    public void setProprietaires(Set<Proprietaire> proprietaires) {
        if (this.proprietaires != null) {
            this.proprietaires.forEach(i -> i.setAdmin(null));
        }
        if (proprietaires != null) {
            proprietaires.forEach(i -> i.setAdmin(this));
        }
        this.proprietaires = proprietaires;
    }

    public Admin proprietaires(Set<Proprietaire> proprietaires) {
        this.setProprietaires(proprietaires);
        return this;
    }

    public Admin addProprietaires(Proprietaire proprietaire) {
        this.proprietaires.add(proprietaire);
        proprietaire.setAdmin(this);
        return this;
    }

    public Admin removeProprietaires(Proprietaire proprietaire) {
        this.proprietaires.remove(proprietaire);
        proprietaire.setAdmin(null);
        return this;
    }

    public Set<Client> getClients() {
        return this.clients;
    }

    public void setClients(Set<Client> clients) {
        if (this.clients != null) {
            this.clients.forEach(i -> i.setAdmin(null));
        }
        if (clients != null) {
            clients.forEach(i -> i.setAdmin(this));
        }
        this.clients = clients;
    }

    public Admin clients(Set<Client> clients) {
        this.setClients(clients);
        return this;
    }

    public Admin addClient(Client client) {
        this.clients.add(client);
        client.setAdmin(this);
        return this;
    }

    public Admin removeClient(Client client) {
        this.clients.remove(client);
        client.setAdmin(null);
        return this;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String user) {
        this.userId = user;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Admin)) {
            return false;
        }
        return getId() != null && getId().equals(((Admin) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Admin{" +
            "id=" + getId() +
            ", organisation='" + getOrganisation() + "'" +
            "}";
    }
}

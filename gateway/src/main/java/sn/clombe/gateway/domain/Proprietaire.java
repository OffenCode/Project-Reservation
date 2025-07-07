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
 * A Proprietaire.
 */
@Table("proprietaire")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Proprietaire implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull(message = "must not be null")
    @Column("ninea")
    private String ninea;

    @Column("adresse")
    private String adresse;

    @Column("telephone")
    private String telephone;

    @org.springframework.data.annotation.Transient
    private User user;

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "proprietaire" }, allowSetters = true)
    private Set<Chauffeur> chauffeurs = new HashSet<>();

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "proprietaires", "clients" }, allowSetters = true)
    private Admin admin;

    @Column("user_id")
    private String userId;

    @Column("admin_id")
    private Long adminId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Proprietaire id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNinea() {
        return this.ninea;
    }

    public Proprietaire ninea(String ninea) {
        this.setNinea(ninea);
        return this;
    }

    public void setNinea(String ninea) {
        this.ninea = ninea;
    }

    public String getAdresse() {
        return this.adresse;
    }

    public Proprietaire adresse(String adresse) {
        this.setAdresse(adresse);
        return this;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public Proprietaire telephone(String telephone) {
        this.setTelephone(telephone);
        return this;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }

    public Proprietaire user(User user) {
        this.setUser(user);
        return this;
    }

    public Set<Chauffeur> getChauffeurs() {
        return this.chauffeurs;
    }

    public void setChauffeurs(Set<Chauffeur> chauffeurs) {
        if (this.chauffeurs != null) {
            this.chauffeurs.forEach(i -> i.setProprietaire(null));
        }
        if (chauffeurs != null) {
            chauffeurs.forEach(i -> i.setProprietaire(this));
        }
        this.chauffeurs = chauffeurs;
    }

    public Proprietaire chauffeurs(Set<Chauffeur> chauffeurs) {
        this.setChauffeurs(chauffeurs);
        return this;
    }

    public Proprietaire addChauffeur(Chauffeur chauffeur) {
        this.chauffeurs.add(chauffeur);
        chauffeur.setProprietaire(this);
        return this;
    }

    public Proprietaire removeChauffeur(Chauffeur chauffeur) {
        this.chauffeurs.remove(chauffeur);
        chauffeur.setProprietaire(null);
        return this;
    }

    public Admin getAdmin() {
        return this.admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
        this.adminId = admin != null ? admin.getId() : null;
    }

    public Proprietaire admin(Admin admin) {
        this.setAdmin(admin);
        return this;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String user) {
        this.userId = user;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public void setAdminId(Long admin) {
        this.adminId = admin;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Proprietaire)) {
            return false;
        }
        return getId() != null && getId().equals(((Proprietaire) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Proprietaire{" +
            "id=" + getId() +
            ", ninea='" + getNinea() + "'" +
            ", adresse='" + getAdresse() + "'" +
            ", telephone='" + getTelephone() + "'" +
            "}";
    }
}

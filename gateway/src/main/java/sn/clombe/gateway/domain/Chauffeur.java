package sn.clombe.gateway.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A Chauffeur.
 */
@Table("chauffeur")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Chauffeur implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull(message = "must not be null")
    @Column("numero_permis")
    private String numeroPermis;

    @Column("adresse")
    private String adresse;

    @Column("telephone")
    private String telephone;

    @Column("date_naissance")
    private LocalDate dateNaissance;

    @org.springframework.data.annotation.Transient
    private User user;

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "chauffeurs", "admin" }, allowSetters = true)
    private Proprietaire proprietaire;

    @Column("user_id")
    private String userId;

    @Column("proprietaire_id")
    private Long proprietaireId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Chauffeur id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroPermis() {
        return this.numeroPermis;
    }

    public Chauffeur numeroPermis(String numeroPermis) {
        this.setNumeroPermis(numeroPermis);
        return this;
    }

    public void setNumeroPermis(String numeroPermis) {
        this.numeroPermis = numeroPermis;
    }

    public String getAdresse() {
        return this.adresse;
    }

    public Chauffeur adresse(String adresse) {
        this.setAdresse(adresse);
        return this;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public Chauffeur telephone(String telephone) {
        this.setTelephone(telephone);
        return this;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public LocalDate getDateNaissance() {
        return this.dateNaissance;
    }

    public Chauffeur dateNaissance(LocalDate dateNaissance) {
        this.setDateNaissance(dateNaissance);
        return this;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }

    public Chauffeur user(User user) {
        this.setUser(user);
        return this;
    }

    public Proprietaire getProprietaire() {
        return this.proprietaire;
    }

    public void setProprietaire(Proprietaire proprietaire) {
        this.proprietaire = proprietaire;
        this.proprietaireId = proprietaire != null ? proprietaire.getId() : null;
    }

    public Chauffeur proprietaire(Proprietaire proprietaire) {
        this.setProprietaire(proprietaire);
        return this;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String user) {
        this.userId = user;
    }

    public Long getProprietaireId() {
        return this.proprietaireId;
    }

    public void setProprietaireId(Long proprietaire) {
        this.proprietaireId = proprietaire;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Chauffeur)) {
            return false;
        }
        return getId() != null && getId().equals(((Chauffeur) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Chauffeur{" +
            "id=" + getId() +
            ", numeroPermis='" + getNumeroPermis() + "'" +
            ", adresse='" + getAdresse() + "'" +
            ", telephone='" + getTelephone() + "'" +
            ", dateNaissance='" + getDateNaissance() + "'" +
            "}";
    }
}

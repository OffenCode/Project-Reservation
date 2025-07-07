package sn.clombe.vehicule.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import sn.clombe.vehicule.domain.enumeration.EtatVehicule;
import sn.clombe.vehicule.domain.enumeration.Status;

/**
 * A Vehicule.
 */
@Entity
@Table(name = "vehicule")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Vehicule implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "matricule", nullable = false, unique = true)
    private String matricule;

    @Column(name = "marque", unique = true)
    private String marque;

    @Column(name = "annee")
    private Integer annee;

    @Column(name = "proprietaire_id", unique = true)
    private Long proprietaireId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(name = "etat")
    private EtatVehicule etat;

    @Column(name = "a_gps")
    private Boolean aGps;

    @JsonIgnoreProperties(value = { "vehicule" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private Coordonnees coordonneeActuelle;

    @JsonIgnoreProperties(value = { "vehicule" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY, mappedBy = "vehicule")
    private Camion camion;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Vehicule id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricule() {
        return this.matricule;
    }

    public Vehicule matricule(String matricule) {
        this.setMatricule(matricule);
        return this;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getMarque() {
        return this.marque;
    }

    public Vehicule marque(String marque) {
        this.setMarque(marque);
        return this;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public Integer getAnnee() {
        return this.annee;
    }

    public Vehicule annee(Integer annee) {
        this.setAnnee(annee);
        return this;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }

    public Long getProprietaireId() {
        return this.proprietaireId;
    }

    public Vehicule proprietaireId(Long proprietaireId) {
        this.setProprietaireId(proprietaireId);
        return this;
    }

    public void setProprietaireId(Long proprietaireId) {
        this.proprietaireId = proprietaireId;
    }

    public Status getStatus() {
        return this.status;
    }

    public Vehicule status(Status status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public EtatVehicule getEtat() {
        return this.etat;
    }

    public Vehicule etat(EtatVehicule etat) {
        this.setEtat(etat);
        return this;
    }

    public void setEtat(EtatVehicule etat) {
        this.etat = etat;
    }

    public Boolean getaGps() {
        return this.aGps;
    }

    public Vehicule aGps(Boolean aGps) {
        this.setaGps(aGps);
        return this;
    }

    public void setaGps(Boolean aGps) {
        this.aGps = aGps;
    }

    public Coordonnees getCoordonneeActuelle() {
        return this.coordonneeActuelle;
    }

    public void setCoordonneeActuelle(Coordonnees coordonnees) {
        this.coordonneeActuelle = coordonnees;
    }

    public Vehicule coordonneeActuelle(Coordonnees coordonnees) {
        this.setCoordonneeActuelle(coordonnees);
        return this;
    }

    public Camion getCamion() {
        return this.camion;
    }

    public void setCamion(Camion camion) {
        if (this.camion != null) {
            this.camion.setVehicule(null);
        }
        if (camion != null) {
            camion.setVehicule(this);
        }
        this.camion = camion;
    }

    public Vehicule camion(Camion camion) {
        this.setCamion(camion);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicule)) {
            return false;
        }
        return getId() != null && getId().equals(((Vehicule) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Vehicule{" +
            "id=" + getId() +
            ", matricule='" + getMatricule() + "'" +
            ", marque='" + getMarque() + "'" +
            ", annee=" + getAnnee() +
            ", proprietaireId=" + getProprietaireId() +
            ", status='" + getStatus() + "'" +
            ", etat='" + getEtat() + "'" +
            ", aGps='" + getaGps() + "'" +
            "}";
    }
}

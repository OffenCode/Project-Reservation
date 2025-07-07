package sn.clombe.vehicule.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import sn.clombe.vehicule.domain.enumeration.TypeCamion;

/**
 * A Camion.
 */
@Entity
@Table(name = "camion")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Camion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Column(name = "nb_essieux")
    private Integer nbEssieux;

    @Column(name = "longueur")
    private Integer longueur;

    @Column(name = "hauteur")
    private Integer hauteur;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private TypeCamion type;

    @JsonIgnoreProperties(value = { "coordonneeActuelle", "camion" }, allowSetters = true)
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull
    @JoinColumn(unique = true)
    private Vehicule vehicule;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Camion id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNbEssieux() {
        return this.nbEssieux;
    }

    public Camion nbEssieux(Integer nbEssieux) {
        this.setNbEssieux(nbEssieux);
        return this;
    }

    public void setNbEssieux(Integer nbEssieux) {
        this.nbEssieux = nbEssieux;
    }

    public Integer getLongueur() {
        return this.longueur;
    }

    public Camion longueur(Integer longueur) {
        this.setLongueur(longueur);
        return this;
    }

    public void setLongueur(Integer longueur) {
        this.longueur = longueur;
    }

    public Integer getHauteur() {
        return this.hauteur;
    }

    public Camion hauteur(Integer hauteur) {
        this.setHauteur(hauteur);
        return this;
    }

    public void setHauteur(Integer hauteur) {
        this.hauteur = hauteur;
    }

    public TypeCamion getType() {
        return this.type;
    }

    public Camion type(TypeCamion type) {
        this.setType(type);
        return this;
    }

    public void setType(TypeCamion type) {
        this.type = type;
    }

    public Vehicule getVehicule() {
        return this.vehicule;
    }

    public void setVehicule(Vehicule vehicule) {
        this.vehicule = vehicule;
    }

    public Camion vehicule(Vehicule vehicule) {
        this.setVehicule(vehicule);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Camion)) {
            return false;
        }
        return getId() != null && getId().equals(((Camion) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Camion{" +
            "id=" + getId() +
            ", nbEssieux=" + getNbEssieux() +
            ", longueur=" + getLongueur() +
            ", hauteur=" + getHauteur() +
            ", type='" + getType() + "'" +
            "}";
    }
}

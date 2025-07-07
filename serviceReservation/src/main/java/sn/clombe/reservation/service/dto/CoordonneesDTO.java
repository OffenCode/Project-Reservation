package sn.clombe.reservation.service.dto;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link sn.clombe.reservation.domain.Coordonnees} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CoordonneesDTO implements Serializable {

    private Long id;

    private Double latitude;

    private Double longitude;

    private Instant timestamp;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CoordonneesDTO)) {
            return false;
        }

        CoordonneesDTO coordonneesDTO = (CoordonneesDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, coordonneesDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CoordonneesDTO{" +
            "id=" + getId() +
            ", latitude=" + getLatitude() +
            ", longitude=" + getLongitude() +
            ", timestamp='" + getTimestamp() + "'" +
            "}";
    }
}

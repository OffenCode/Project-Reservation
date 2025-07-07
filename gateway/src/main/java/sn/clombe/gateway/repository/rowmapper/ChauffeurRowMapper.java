package sn.clombe.gateway.repository.rowmapper;

import io.r2dbc.spi.Row;
import java.time.LocalDate;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;
import sn.clombe.gateway.domain.Chauffeur;

/**
 * Converter between {@link Row} to {@link Chauffeur}, with proper type conversions.
 */
@Service
public class ChauffeurRowMapper implements BiFunction<Row, String, Chauffeur> {

    private final ColumnConverter converter;

    public ChauffeurRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Chauffeur} stored in the database.
     */
    @Override
    public Chauffeur apply(Row row, String prefix) {
        Chauffeur entity = new Chauffeur();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setNumeroPermis(converter.fromRow(row, prefix + "_numero_permis", String.class));
        entity.setAdresse(converter.fromRow(row, prefix + "_adresse", String.class));
        entity.setTelephone(converter.fromRow(row, prefix + "_telephone", String.class));
        entity.setDateNaissance(converter.fromRow(row, prefix + "_date_naissance", LocalDate.class));
        entity.setUserId(converter.fromRow(row, prefix + "_user_id", String.class));
        entity.setProprietaireId(converter.fromRow(row, prefix + "_proprietaire_id", Long.class));
        return entity;
    }
}

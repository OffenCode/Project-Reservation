package sn.clombe.gateway.repository.rowmapper;

import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;
import sn.clombe.gateway.domain.Proprietaire;

/**
 * Converter between {@link Row} to {@link Proprietaire}, with proper type conversions.
 */
@Service
public class ProprietaireRowMapper implements BiFunction<Row, String, Proprietaire> {

    private final ColumnConverter converter;

    public ProprietaireRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Proprietaire} stored in the database.
     */
    @Override
    public Proprietaire apply(Row row, String prefix) {
        Proprietaire entity = new Proprietaire();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setNinea(converter.fromRow(row, prefix + "_ninea", String.class));
        entity.setAdresse(converter.fromRow(row, prefix + "_adresse", String.class));
        entity.setTelephone(converter.fromRow(row, prefix + "_telephone", String.class));
        entity.setUserId(converter.fromRow(row, prefix + "_user_id", String.class));
        entity.setAdminId(converter.fromRow(row, prefix + "_admin_id", Long.class));
        return entity;
    }
}

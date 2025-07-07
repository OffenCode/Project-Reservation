package sn.clombe.gateway.repository.rowmapper;

import io.r2dbc.spi.Row;
import java.time.Instant;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;
import sn.clombe.gateway.domain.Coordonnees;

/**
 * Converter between {@link Row} to {@link Coordonnees}, with proper type conversions.
 */
@Service
public class CoordonneesRowMapper implements BiFunction<Row, String, Coordonnees> {

    private final ColumnConverter converter;

    public CoordonneesRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Coordonnees} stored in the database.
     */
    @Override
    public Coordonnees apply(Row row, String prefix) {
        Coordonnees entity = new Coordonnees();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setLatitude(converter.fromRow(row, prefix + "_latitude", Double.class));
        entity.setLongitude(converter.fromRow(row, prefix + "_longitude", Double.class));
        entity.setTimestamp(converter.fromRow(row, prefix + "_timestamp", Instant.class));
        return entity;
    }
}

package sn.clombe.gateway.repository.rowmapper;

import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;
import sn.clombe.gateway.domain.Client;

/**
 * Converter between {@link Row} to {@link Client}, with proper type conversions.
 */
@Service
public class ClientRowMapper implements BiFunction<Row, String, Client> {

    private final ColumnConverter converter;

    public ClientRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Client} stored in the database.
     */
    @Override
    public Client apply(Row row, String prefix) {
        Client entity = new Client();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setNinea(converter.fromRow(row, prefix + "_ninea", String.class));
        entity.setRegistreCommerce(converter.fromRow(row, prefix + "_registre_commerce", Integer.class));
        entity.setAdresse(converter.fromRow(row, prefix + "_adresse", String.class));
        entity.setTelephone(converter.fromRow(row, prefix + "_telephone", String.class));
        entity.setUserId(converter.fromRow(row, prefix + "_user_id", String.class));
        entity.setCoordonneeActuelleId(converter.fromRow(row, prefix + "_coordonnee_actuelle_id", Long.class));
        entity.setAdminId(converter.fromRow(row, prefix + "_admin_id", Long.class));
        return entity;
    }
}

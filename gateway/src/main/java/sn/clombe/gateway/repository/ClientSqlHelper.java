package sn.clombe.gateway.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Table;

public class ClientSqlHelper {

    public static List<Expression> getColumns(Table table, String columnPrefix) {
        List<Expression> columns = new ArrayList<>();
        columns.add(Column.aliased("id", table, columnPrefix + "_id"));
        columns.add(Column.aliased("ninea", table, columnPrefix + "_ninea"));
        columns.add(Column.aliased("registre_commerce", table, columnPrefix + "_registre_commerce"));
        columns.add(Column.aliased("adresse", table, columnPrefix + "_adresse"));
        columns.add(Column.aliased("telephone", table, columnPrefix + "_telephone"));

        columns.add(Column.aliased("user_id", table, columnPrefix + "_user_id"));
        columns.add(Column.aliased("coordonnee_actuelle_id", table, columnPrefix + "_coordonnee_actuelle_id"));
        columns.add(Column.aliased("admin_id", table, columnPrefix + "_admin_id"));
        return columns;
    }
}

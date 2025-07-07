package sn.clombe.gateway.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Table;

public class ChauffeurSqlHelper {

    public static List<Expression> getColumns(Table table, String columnPrefix) {
        List<Expression> columns = new ArrayList<>();
        columns.add(Column.aliased("id", table, columnPrefix + "_id"));
        columns.add(Column.aliased("numero_permis", table, columnPrefix + "_numero_permis"));
        columns.add(Column.aliased("adresse", table, columnPrefix + "_adresse"));
        columns.add(Column.aliased("telephone", table, columnPrefix + "_telephone"));
        columns.add(Column.aliased("date_naissance", table, columnPrefix + "_date_naissance"));

        columns.add(Column.aliased("user_id", table, columnPrefix + "_user_id"));
        columns.add(Column.aliased("proprietaire_id", table, columnPrefix + "_proprietaire_id"));
        return columns;
    }
}

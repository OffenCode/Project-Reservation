package sn.clombe.gateway.repository;

import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.convert.R2dbcConverter;
import org.springframework.data.r2dbc.core.R2dbcEntityOperations;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.r2dbc.repository.support.SimpleR2dbcRepository;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Comparison;
import org.springframework.data.relational.core.sql.Condition;
import org.springframework.data.relational.core.sql.Conditions;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Select;
import org.springframework.data.relational.core.sql.SelectBuilder.SelectFromAndJoinCondition;
import org.springframework.data.relational.core.sql.Table;
import org.springframework.data.relational.repository.support.MappingRelationalEntityInformation;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.r2dbc.core.RowsFetchSpec;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.domain.Client;
import sn.clombe.gateway.repository.rowmapper.AdminRowMapper;
import sn.clombe.gateway.repository.rowmapper.ClientRowMapper;
import sn.clombe.gateway.repository.rowmapper.CoordonneesRowMapper;
import sn.clombe.gateway.repository.rowmapper.UserRowMapper;

/**
 * Spring Data R2DBC custom repository implementation for the Client entity.
 */
@SuppressWarnings("unused")
class ClientRepositoryInternalImpl extends SimpleR2dbcRepository<Client, Long> implements ClientRepositoryInternal {

    private final DatabaseClient db;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final EntityManager entityManager;

    private final UserRowMapper userMapper;
    private final CoordonneesRowMapper coordonneesMapper;
    private final AdminRowMapper adminMapper;
    private final ClientRowMapper clientMapper;

    private static final Table entityTable = Table.aliased("client", EntityManager.ENTITY_ALIAS);
    private static final Table userTable = Table.aliased("sc_user", "e_user");
    private static final Table coordonneeActuelleTable = Table.aliased("coordonnees", "coordonneeActuelle");
    private static final Table adminTable = Table.aliased("admin", "e_admin");

    public ClientRepositoryInternalImpl(
        R2dbcEntityTemplate template,
        EntityManager entityManager,
        UserRowMapper userMapper,
        CoordonneesRowMapper coordonneesMapper,
        AdminRowMapper adminMapper,
        ClientRowMapper clientMapper,
        R2dbcEntityOperations entityOperations,
        R2dbcConverter converter
    ) {
        super(
            new MappingRelationalEntityInformation(converter.getMappingContext().getRequiredPersistentEntity(Client.class)),
            entityOperations,
            converter
        );
        this.db = template.getDatabaseClient();
        this.r2dbcEntityTemplate = template;
        this.entityManager = entityManager;
        this.userMapper = userMapper;
        this.coordonneesMapper = coordonneesMapper;
        this.adminMapper = adminMapper;
        this.clientMapper = clientMapper;
    }

    @Override
    public Flux<Client> findAllBy(Pageable pageable) {
        return createQuery(pageable, null).all();
    }

    RowsFetchSpec<Client> createQuery(Pageable pageable, Condition whereClause) {
        List<Expression> columns = ClientSqlHelper.getColumns(entityTable, EntityManager.ENTITY_ALIAS);
        columns.addAll(UserSqlHelper.getColumns(userTable, "user"));
        columns.addAll(CoordonneesSqlHelper.getColumns(coordonneeActuelleTable, "coordonneeActuelle"));
        columns.addAll(AdminSqlHelper.getColumns(adminTable, "admin"));
        SelectFromAndJoinCondition selectFrom = Select.builder()
            .select(columns)
            .from(entityTable)
            .leftOuterJoin(userTable)
            .on(Column.create("user_id", entityTable))
            .equals(Column.create("id", userTable))
            .leftOuterJoin(coordonneeActuelleTable)
            .on(Column.create("coordonnee_actuelle_id", entityTable))
            .equals(Column.create("id", coordonneeActuelleTable))
            .leftOuterJoin(adminTable)
            .on(Column.create("admin_id", entityTable))
            .equals(Column.create("id", adminTable));
        // we do not support Criteria here for now as of https://github.com/jhipster/generator-jhipster/issues/18269
        String select = entityManager.createSelect(selectFrom, Client.class, pageable, whereClause);
        return db.sql(select).map(this::process);
    }

    @Override
    public Flux<Client> findAll() {
        return findAllBy(null);
    }

    @Override
    public Mono<Client> findById(Long id) {
        Comparison whereClause = Conditions.isEqual(entityTable.column("id"), Conditions.just(id.toString()));
        return createQuery(null, whereClause).one();
    }

    @Override
    public Mono<Client> findOneWithEagerRelationships(Long id) {
        return findById(id);
    }

    @Override
    public Flux<Client> findAllWithEagerRelationships() {
        return findAll();
    }

    @Override
    public Flux<Client> findAllWithEagerRelationships(Pageable page) {
        return findAllBy(page);
    }

    private Client process(Row row, RowMetadata metadata) {
        Client entity = clientMapper.apply(row, "e");
        entity.setUser(userMapper.apply(row, "user"));
        entity.setCoordonneeActuelle(coordonneesMapper.apply(row, "coordonneeActuelle"));
        entity.setAdmin(adminMapper.apply(row, "admin"));
        return entity;
    }

    @Override
    public <S extends Client> Mono<S> save(S entity) {
        return super.save(entity);
    }
}

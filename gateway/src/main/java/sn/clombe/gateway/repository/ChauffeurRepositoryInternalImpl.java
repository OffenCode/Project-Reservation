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
import sn.clombe.gateway.domain.Chauffeur;
import sn.clombe.gateway.repository.rowmapper.ChauffeurRowMapper;
import sn.clombe.gateway.repository.rowmapper.ProprietaireRowMapper;
import sn.clombe.gateway.repository.rowmapper.UserRowMapper;

/**
 * Spring Data R2DBC custom repository implementation for the Chauffeur entity.
 */
@SuppressWarnings("unused")
class ChauffeurRepositoryInternalImpl extends SimpleR2dbcRepository<Chauffeur, Long> implements ChauffeurRepositoryInternal {

    private final DatabaseClient db;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final EntityManager entityManager;

    private final UserRowMapper userMapper;
    private final ProprietaireRowMapper proprietaireMapper;
    private final ChauffeurRowMapper chauffeurMapper;

    private static final Table entityTable = Table.aliased("chauffeur", EntityManager.ENTITY_ALIAS);
    private static final Table userTable = Table.aliased("sc_user", "e_user");
    private static final Table proprietaireTable = Table.aliased("proprietaire", "proprietaire");

    public ChauffeurRepositoryInternalImpl(
        R2dbcEntityTemplate template,
        EntityManager entityManager,
        UserRowMapper userMapper,
        ProprietaireRowMapper proprietaireMapper,
        ChauffeurRowMapper chauffeurMapper,
        R2dbcEntityOperations entityOperations,
        R2dbcConverter converter
    ) {
        super(
            new MappingRelationalEntityInformation(converter.getMappingContext().getRequiredPersistentEntity(Chauffeur.class)),
            entityOperations,
            converter
        );
        this.db = template.getDatabaseClient();
        this.r2dbcEntityTemplate = template;
        this.entityManager = entityManager;
        this.userMapper = userMapper;
        this.proprietaireMapper = proprietaireMapper;
        this.chauffeurMapper = chauffeurMapper;
    }

    @Override
    public Flux<Chauffeur> findAllBy(Pageable pageable) {
        return createQuery(pageable, null).all();
    }

    RowsFetchSpec<Chauffeur> createQuery(Pageable pageable, Condition whereClause) {
        List<Expression> columns = ChauffeurSqlHelper.getColumns(entityTable, EntityManager.ENTITY_ALIAS);
        columns.addAll(UserSqlHelper.getColumns(userTable, "user"));
        columns.addAll(ProprietaireSqlHelper.getColumns(proprietaireTable, "proprietaire"));
        SelectFromAndJoinCondition selectFrom = Select.builder()
            .select(columns)
            .from(entityTable)
            .leftOuterJoin(userTable)
            .on(Column.create("user_id", entityTable))
            .equals(Column.create("id", userTable))
            .leftOuterJoin(proprietaireTable)
            .on(Column.create("proprietaire_id", entityTable))
            .equals(Column.create("id", proprietaireTable));
        // we do not support Criteria here for now as of https://github.com/jhipster/generator-jhipster/issues/18269
        String select = entityManager.createSelect(selectFrom, Chauffeur.class, pageable, whereClause);
        return db.sql(select).map(this::process);
    }

    @Override
    public Flux<Chauffeur> findAll() {
        return findAllBy(null);
    }

    @Override
    public Mono<Chauffeur> findById(Long id) {
        Comparison whereClause = Conditions.isEqual(entityTable.column("id"), Conditions.just(id.toString()));
        return createQuery(null, whereClause).one();
    }

    @Override
    public Mono<Chauffeur> findOneWithEagerRelationships(Long id) {
        return findById(id);
    }

    @Override
    public Flux<Chauffeur> findAllWithEagerRelationships() {
        return findAll();
    }

    @Override
    public Flux<Chauffeur> findAllWithEagerRelationships(Pageable page) {
        return findAllBy(page);
    }

    private Chauffeur process(Row row, RowMetadata metadata) {
        Chauffeur entity = chauffeurMapper.apply(row, "e");
        entity.setUser(userMapper.apply(row, "user"));
        entity.setProprietaire(proprietaireMapper.apply(row, "proprietaire"));
        return entity;
    }

    @Override
    public <S extends Chauffeur> Mono<S> save(S entity) {
        return super.save(entity);
    }
}

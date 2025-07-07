package sn.clombe.gateway.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.domain.Coordonnees;

/**
 * Spring Data R2DBC repository for the Coordonnees entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CoordonneesRepository extends ReactiveCrudRepository<Coordonnees, Long>, CoordonneesRepositoryInternal {
    Flux<Coordonnees> findAllBy(Pageable pageable);

    @Query("SELECT * FROM coordonnees entity WHERE entity.id not in (select client_id from client)")
    Flux<Coordonnees> findAllWhereClientIsNull();

    @Override
    <S extends Coordonnees> Mono<S> save(S entity);

    @Override
    Flux<Coordonnees> findAll();

    @Override
    Mono<Coordonnees> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface CoordonneesRepositoryInternal {
    <S extends Coordonnees> Mono<S> save(S entity);

    Flux<Coordonnees> findAllBy(Pageable pageable);

    Flux<Coordonnees> findAll();

    Mono<Coordonnees> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<Coordonnees> findAllBy(Pageable pageable, Criteria criteria);
}

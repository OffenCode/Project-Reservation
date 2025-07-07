package sn.clombe.gateway.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.domain.Chauffeur;

/**
 * Spring Data R2DBC repository for the Chauffeur entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ChauffeurRepository extends ReactiveCrudRepository<Chauffeur, Long>, ChauffeurRepositoryInternal {
    Flux<Chauffeur> findAllBy(Pageable pageable);

    @Override
    Mono<Chauffeur> findOneWithEagerRelationships(Long id);

    @Override
    Flux<Chauffeur> findAllWithEagerRelationships();

    @Override
    Flux<Chauffeur> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM chauffeur entity WHERE entity.user_id = :id")
    Flux<Chauffeur> findByUser(Long id);

    @Query("SELECT * FROM chauffeur entity WHERE entity.user_id IS NULL")
    Flux<Chauffeur> findAllWhereUserIsNull();

    @Query("SELECT * FROM chauffeur entity WHERE entity.proprietaire_id = :id")
    Flux<Chauffeur> findByProprietaire(Long id);

    @Query("SELECT * FROM chauffeur entity WHERE entity.proprietaire_id IS NULL")
    Flux<Chauffeur> findAllWhereProprietaireIsNull();

    @Override
    <S extends Chauffeur> Mono<S> save(S entity);

    @Override
    Flux<Chauffeur> findAll();

    @Override
    Mono<Chauffeur> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface ChauffeurRepositoryInternal {
    <S extends Chauffeur> Mono<S> save(S entity);

    Flux<Chauffeur> findAllBy(Pageable pageable);

    Flux<Chauffeur> findAll();

    Mono<Chauffeur> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<Chauffeur> findAllBy(Pageable pageable, Criteria criteria);

    Mono<Chauffeur> findOneWithEagerRelationships(Long id);

    Flux<Chauffeur> findAllWithEagerRelationships();

    Flux<Chauffeur> findAllWithEagerRelationships(Pageable page);

    Mono<Void> deleteById(Long id);
}

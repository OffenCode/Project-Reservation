package sn.clombe.gateway.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.domain.Admin;

/**
 * Spring Data R2DBC repository for the Admin entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AdminRepository extends ReactiveCrudRepository<Admin, Long>, AdminRepositoryInternal {
    Flux<Admin> findAllBy(Pageable pageable);

    @Override
    Mono<Admin> findOneWithEagerRelationships(Long id);

    @Override
    Flux<Admin> findAllWithEagerRelationships();

    @Override
    Flux<Admin> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM admin entity WHERE entity.user_id = :id")
    Flux<Admin> findByUser(Long id);

    @Query("SELECT * FROM admin entity WHERE entity.user_id IS NULL")
    Flux<Admin> findAllWhereUserIsNull();

    @Override
    <S extends Admin> Mono<S> save(S entity);

    @Override
    Flux<Admin> findAll();

    @Override
    Mono<Admin> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface AdminRepositoryInternal {
    <S extends Admin> Mono<S> save(S entity);

    Flux<Admin> findAllBy(Pageable pageable);

    Flux<Admin> findAll();

    Mono<Admin> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<Admin> findAllBy(Pageable pageable, Criteria criteria);

    Mono<Admin> findOneWithEagerRelationships(Long id);

    Flux<Admin> findAllWithEagerRelationships();

    Flux<Admin> findAllWithEagerRelationships(Pageable page);

    Mono<Void> deleteById(Long id);
}

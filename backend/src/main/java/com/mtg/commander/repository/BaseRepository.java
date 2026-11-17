package com.mtg.commander.repository;

import org.springframework.data.jpa.repository.JPARepository;
import org.springframework.data.jpa.repository.JPASpecificationExceutor;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Intended shared JPA repository contract for persisted game and player entities.
 * The persistence layer is part of the planned backend refactor.
 */
@NoRepositoryBean
public interface BaseRepository<T, D extends Serializable> extends JPARepository<T, D>, JPASpecificationExceutor {

}

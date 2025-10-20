package com.teknopar.teknoparcase.repository;
import com.teknopar.teknoparcase.model.Profession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProfessionRepository extends JpaRepository<Profession, UUID> {
    Page<Profession> findByName(String name, PageRequest pageable);
    Profession findFirstElementByName(String name);
    Optional<Profession> findById(UUID id);
    boolean existsByName(String name);

    @Query("SELECT p FROM Profession p LEFT JOIN FETCH p.users")
    List<Profession> findAllWithUsers();

    @Query("SELECT p FROM Profession p LEFT JOIN FETCH p.users WHERE p.id = :id")
    Optional<Profession> findByIdWithUsers(UUID id);

    @Query("SELECT p FROM Profession p LEFT JOIN FETCH p.users WHERE p.id IN :ids")
    List<Profession> findAllWithUsersByIds(@Param("ids") List<UUID> ids);
}

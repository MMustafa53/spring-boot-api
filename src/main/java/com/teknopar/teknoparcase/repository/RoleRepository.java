package com.teknopar.teknoparcase.repository;

import com.teknopar.teknoparcase.model.ERole;
import com.teknopar.teknoparcase.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(ERole name);
}

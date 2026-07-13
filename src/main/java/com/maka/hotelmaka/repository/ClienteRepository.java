package com.maka.hotelmaka.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.maka.hotelmaka.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    @Query(value = "SELECT * FROM clientes WHERE dni = :dni", nativeQuery = true)
    Optional<Cliente> buscarClientePorDni(@Param("dni") String dni);

    boolean existsByDni(String dni);

    boolean existsByTelefono(String telefono);
}
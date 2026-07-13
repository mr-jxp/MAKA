package com.maka.hotelmaka.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.maka.hotelmaka.entity.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    List<Reserva> findByFechaEntradaBetween(LocalDate inicio, LocalDate fin);

    long countByEstado(String estado);

    List<Reserva> findByEstado(String estado);

    List<Reserva> findTop3ByEstadoOrderByIdDesc(String estado);

    @Query(value = """
            SELECT COUNT(DISTINCT r.cliente_id)
            FROM reservas r
            WHERE r.estado = 'Activa'
            """, nativeQuery = true)
    long contarClientesActivos();

    @Query(value = """
            SELECT r.*
            FROM reservas r
            INNER JOIN clientes c ON r.cliente_id = c.id
            WHERE c.dni = :dni
            """, nativeQuery = true)
    List<Reserva> buscarReservasPorDni(@Param("dni") String dni);
}
package com.maka.hotelmaka.repository;

import com.maka.hotelmaka.entity.ReservaServicio;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservaServicioRepository extends JpaRepository<ReservaServicio, Integer> {

    @Transactional
    void deleteByReservaId(Integer reservaId);

}
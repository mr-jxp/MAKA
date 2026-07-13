package com.maka.hotelmaka.repository;

import com.maka.hotelmaka.entity.Habitacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HabitacionRepository extends JpaRepository<Habitacion, Integer> {
    List<Habitacion> findByEstado(String estado);

    long countByEstado(String estado);
}
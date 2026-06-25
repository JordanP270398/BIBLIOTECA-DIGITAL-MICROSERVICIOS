package com.uisrael.svc_prestamos.repository;

import com.uisrael.svc_prestamos.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestamoRepository extends JpaRepository<Prestamo, String> {
}

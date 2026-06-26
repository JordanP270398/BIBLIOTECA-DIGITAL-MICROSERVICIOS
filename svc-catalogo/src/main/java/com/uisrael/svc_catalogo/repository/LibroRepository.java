package com.uisrael.svc_catalogo.repository;

import com.uisrael.svc_catalogo.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibroRepository extends JpaRepository<Libro, String> {
}

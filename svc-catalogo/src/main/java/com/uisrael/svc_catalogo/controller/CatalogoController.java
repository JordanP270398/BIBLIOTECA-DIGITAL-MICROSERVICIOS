package com.uisrael.svc_catalogo.controller;

import com.uisrael.svc_catalogo.model.Libro;
import com.uisrael.svc_catalogo.model.RespuestaCache;
import com.uisrael.svc_catalogo.service.CatalogoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CatalogoController {
    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping({"", "/"})
    public RespuestaCache<List<Libro>> listar() {
        return catalogoService.listar();
    }

    @GetMapping("/{isbn}")
    public ResponseEntity<RespuestaCache<Libro>> buscar(@PathVariable String isbn) {
        return catalogoService.buscarPorIsbn(isbn)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping({"", "/"})
    public ResponseEntity<RespuestaCache<Libro>> crear(@RequestBody Libro libro) {
        return ResponseEntity.ok(catalogoService.crear(libro));
    }
}

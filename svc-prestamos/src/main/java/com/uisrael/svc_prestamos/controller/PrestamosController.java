package com.uisrael.svc_prestamos.controller;

import com.uisrael.svc_prestamos.model.Prestamo;
import com.uisrael.svc_prestamos.model.RespuestaCache;
import com.uisrael.svc_prestamos.service.PrestamosService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PrestamosController {
    private final PrestamosService prestamosService;

    public PrestamosController(PrestamosService prestamosService) {
        this.prestamosService = prestamosService;
    }

    @GetMapping({"", "/"})
    public RespuestaCache<List<Prestamo>> listar() {
        return prestamosService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespuestaCache<Prestamo>> buscar(@PathVariable String id) {
        return prestamosService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping({"", "/"})
    public ResponseEntity<RespuestaCache<Prestamo>> crear(@RequestBody Prestamo prestamo) {
        return ResponseEntity.ok(prestamosService.crear(prestamo));
    }
}

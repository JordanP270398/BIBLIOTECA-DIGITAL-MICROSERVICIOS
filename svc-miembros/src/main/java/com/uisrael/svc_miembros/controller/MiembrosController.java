package com.uisrael.svc_miembros.controller;

import com.uisrael.svc_miembros.model.Miembro;
import com.uisrael.svc_miembros.model.RespuestaCache;
import com.uisrael.svc_miembros.service.MiembrosService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MiembrosController {
    private final MiembrosService miembrosService;

    public MiembrosController(MiembrosService miembrosService) {
        this.miembrosService = miembrosService;
    }

    @GetMapping({"", "/"})
    public RespuestaCache<List<Miembro>> listar() {
        return miembrosService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespuestaCache<Miembro>> buscar(@PathVariable String id) {
        return miembrosService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping({"", "/"})
    public ResponseEntity<RespuestaCache<Miembro>> crear(@RequestBody Miembro miembro) {
        return ResponseEntity.ok(miembrosService.crear(miembro));
    }
}

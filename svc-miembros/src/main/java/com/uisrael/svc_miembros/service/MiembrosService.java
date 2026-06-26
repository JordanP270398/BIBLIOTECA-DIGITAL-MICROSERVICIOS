package com.uisrael.svc_miembros.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uisrael.svc_miembros.model.Miembro;
import com.uisrael.svc_miembros.model.RespuestaCache;
import com.uisrael.svc_miembros.repository.MiembroRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class MiembrosService {
    private static final String LISTA_KEY = "miembros:lista";
    private final AtomicInteger secuencia = new AtomicInteger(1);
    private final MiembroRepository miembroRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    public MiembrosService(MiembroRepository miembroRepository, StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.miembroRepository = miembroRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.secuencia.set((int) miembroRepository.count() + 1);
    }

    public RespuestaCache<List<Miembro>> listar() {
        long inicio = System.currentTimeMillis();
        String cache = redisTemplate.opsForValue().get(LISTA_KEY);
        if (cache != null) {
            return new RespuestaCache<>("CACHE_REDIS", System.currentTimeMillis() - inicio, leerLista(cache));
        }

        simularBaseDatos();
        List<Miembro> miembros = new ArrayList<>(miembroRepository.findAll());
        guardarJson(LISTA_KEY, miembros);
        return new RespuestaCache<>("BASE_DE_DATOS", System.currentTimeMillis() - inicio, miembros);
    }

    public Optional<RespuestaCache<Miembro>> buscarPorId(String id) {
        long inicio = System.currentTimeMillis();
        String key = "miembros:miembro:" + id;
        String cache = redisTemplate.opsForValue().get(key);
        if (cache != null) {
            return Optional.of(new RespuestaCache<>("CACHE_REDIS", System.currentTimeMillis() - inicio, leerObjeto(cache)));
        }

        simularBaseDatos();
        Optional<Miembro> miembro = miembroRepository.findById(id);
        if (miembro.isEmpty()) {
            return Optional.empty();
        }
        guardarJson(key, miembro.get());
        return Optional.of(new RespuestaCache<>("BASE_DE_DATOS", System.currentTimeMillis() - inicio, miembro.get()));
    }

    public RespuestaCache<Miembro> crear(Miembro miembro) {
        long inicio = System.currentTimeMillis();
        if (miembro.getId() == null || miembro.getId().isBlank()) {
            miembro.setId(String.format("M%03d", secuencia.getAndIncrement()));
        }
        if (miembro.getFechaRegistro() == null || miembro.getFechaRegistro().isBlank()) {
            miembro.setFechaRegistro(LocalDate.now(ZoneId.of("America/Bogota")).format(formato));
        }
        if (miembro.getPrestamosActivos() == null) {
            miembro.setPrestamosActivos(0);
        }
        miembroRepository.save(miembro);
        guardarJson("miembros:miembro:" + miembro.getId(), miembro);
        redisTemplate.delete(LISTA_KEY);
        return new RespuestaCache<>("BASE_DE_DATOS", System.currentTimeMillis() - inicio, miembro);
    }

    private void simularBaseDatos() {
        try {
            Thread.sleep(80);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void guardarJson(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(value));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo guardar en Redis", e);
        }
    }

    private List<Miembro> leerLista(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo leer Redis", e);
        }
    }

    private Miembro leerObjeto(String json) {
        try {
            return objectMapper.readValue(json, Miembro.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo leer Redis", e);
        }
    }
}

package com.uisrael.svc_prestamos.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uisrael.svc_prestamos.model.Prestamo;
import com.uisrael.svc_prestamos.model.RespuestaCache;
import com.uisrael.svc_prestamos.repository.PrestamoRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class PrestamosService {
    private static final String LISTA_KEY = "prestamos:lista";
    private final PrestamoRepository prestamoRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    public PrestamosService(PrestamoRepository prestamoRepository, StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.prestamoRepository = prestamoRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public RespuestaCache<List<Prestamo>> listar() {
        long inicio = System.currentTimeMillis();
        String cache = redisTemplate.opsForValue().get(LISTA_KEY);
        if (cache != null) {
            return new RespuestaCache<>("CACHE_REDIS", System.currentTimeMillis() - inicio, leerLista(cache));
        }

        simularBaseDatos();
        List<Prestamo> prestamos = new ArrayList<>(prestamoRepository.findAll());
        guardarJson(LISTA_KEY, prestamos);
        return new RespuestaCache<>("BASE_DE_DATOS", System.currentTimeMillis() - inicio, prestamos);
    }

    public Optional<RespuestaCache<Prestamo>> buscarPorId(String id) {
        long inicio = System.currentTimeMillis();
        String key = "prestamos:prestamo:" + id;
        String cache = redisTemplate.opsForValue().get(key);
        if (cache != null) {
            return Optional.of(new RespuestaCache<>("CACHE_REDIS", System.currentTimeMillis() - inicio, leerObjeto(cache)));
        }

        simularBaseDatos();
        Optional<Prestamo> prestamo = prestamoRepository.findById(id);
        if (prestamo.isEmpty()) {
            return Optional.empty();
        }
        guardarJson(key, prestamo.get());
        return Optional.of(new RespuestaCache<>("BASE_DE_DATOS", System.currentTimeMillis() - inicio, prestamo.get()));
    }

    public RespuestaCache<Prestamo> crear(Prestamo prestamo) {
        long inicio = System.currentTimeMillis();
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Bogota"));
        if (prestamo.getId() == null || prestamo.getId().isBlank()) {
            prestamo.setId("PRE-" + System.currentTimeMillis());
        }
        if (prestamo.getFechaPrestamo() == null || prestamo.getFechaPrestamo().isBlank()) {
            prestamo.setFechaPrestamo(hoy.format(formato));
        }
        if (prestamo.getFechaDevolucionEstimada() == null || prestamo.getFechaDevolucionEstimada().isBlank()) {
            prestamo.setFechaDevolucionEstimada(hoy.plusDays(14).format(formato));
        }
        if (prestamo.getEstado() == null || prestamo.getEstado().isBlank()) {
            prestamo.setEstado("ACTIVO");
        }
        prestamoRepository.save(prestamo);
        guardarJson("prestamos:prestamo:" + prestamo.getId(), prestamo);
        redisTemplate.delete(LISTA_KEY);
        return new RespuestaCache<>("BASE_DE_DATOS", System.currentTimeMillis() - inicio, prestamo);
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

    private List<Prestamo> leerLista(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo leer Redis", e);
        }
    }

    private Prestamo leerObjeto(String json) {
        try {
            return objectMapper.readValue(json, Prestamo.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo leer Redis", e);
        }
    }
}

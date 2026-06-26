package com.uisrael.svc_catalogo.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uisrael.svc_catalogo.model.Libro;
import com.uisrael.svc_catalogo.model.RespuestaCache;
import com.uisrael.svc_catalogo.repository.LibroRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CatalogoService {
    private static final String LISTA_KEY = "catalogo:libros";
    private final LibroRepository libroRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public CatalogoService(LibroRepository libroRepository, StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.libroRepository = libroRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public RespuestaCache<List<Libro>> listar() {
        long inicio = System.currentTimeMillis();
        String cache = redisTemplate.opsForValue().get(LISTA_KEY);
        if (cache != null) {
            return new RespuestaCache<>("CACHE_REDIS", System.currentTimeMillis() - inicio, leerLista(cache));
        }

        simularBaseDatos();
        List<Libro> libros = new ArrayList<>(libroRepository.findAll());
        guardarJson(LISTA_KEY, libros);
        return new RespuestaCache<>("BASE_DE_DATOS", System.currentTimeMillis() - inicio, libros);
    }

    public Optional<RespuestaCache<Libro>> buscarPorIsbn(String isbn) {
        long inicio = System.currentTimeMillis();
        String key = "catalogo:libro:" + isbn;
        String cache = redisTemplate.opsForValue().get(key);
        if (cache != null) {
            return Optional.of(new RespuestaCache<>("CACHE_REDIS", System.currentTimeMillis() - inicio, leerObjeto(cache)));
        }

        simularBaseDatos();
        Optional<Libro> libro = libroRepository.findById(isbn);
        if (libro.isEmpty()) {
            return Optional.empty();
        }
        guardarJson(key, libro.get());
        return Optional.of(new RespuestaCache<>("BASE_DE_DATOS", System.currentTimeMillis() - inicio, libro.get()));
    }

    public RespuestaCache<Libro> crear(Libro libro) {
        long inicio = System.currentTimeMillis();
        if (libro.getDisponible() == null) {
            libro.setDisponible(libro.getCopiasDisponibles() != null && libro.getCopiasDisponibles() > 0);
        }
        libroRepository.save(libro);
        guardarJson("catalogo:libro:" + libro.getIsbn(), libro);
        redisTemplate.delete(LISTA_KEY);
        return new RespuestaCache<>("BASE_DE_DATOS", System.currentTimeMillis() - inicio, libro);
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

    private List<Libro> leerLista(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo leer Redis", e);
        }
    }

    private Libro leerObjeto(String json) {
        try {
            return objectMapper.readValue(json, Libro.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo leer Redis", e);
        }
    }
}

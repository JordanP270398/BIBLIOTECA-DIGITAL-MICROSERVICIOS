package com.uisrael.svc_prestamos.model;

public class RespuestaCache<T> {
    private String origen;
    private long tiempoMs;
    private T datos;

    public RespuestaCache(String origen, long tiempoMs, T datos) {
        this.origen = origen;
        this.tiempoMs = tiempoMs;
        this.datos = datos;
    }

    public String getOrigen() {
        return origen;
    }

    public long getTiempoMs() {
        return tiempoMs;
    }

    public T getDatos() {
        return datos;
    }
}

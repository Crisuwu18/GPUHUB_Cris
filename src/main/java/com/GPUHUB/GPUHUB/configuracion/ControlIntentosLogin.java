package com.GPUHUB.GPUHUB.configuracion;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ControlIntentosLogin {

    private static final int MAXIMO_INTENTOS = 5;
    private static final long BLOQUEO_SEGUNDOS = 15 * 60;

    private final Map<String, Intentos> intentos = new ConcurrentHashMap<>();

    public boolean bloqueado(String cuenta) {
        Intentos registro = intentos.get(normalizar(cuenta));
        return registro != null
                && registro.fallos >= MAXIMO_INTENTOS
                && registro.bloqueadoHasta.isAfter(Instant.now());
    }

    public void fallo(String cuenta) {
        String clave = normalizar(cuenta);
        Intentos registro = intentos.computeIfAbsent(clave, ignored -> new Intentos());
        registro.fallos++;
        if (registro.fallos >= MAXIMO_INTENTOS) {
            registro.bloqueadoHasta = Instant.now().plusSeconds(BLOQUEO_SEGUNDOS);
        }
    }

    public void exitoso(String cuenta) {
        intentos.remove(normalizar(cuenta));
    }

    private String normalizar(String cuenta) {
        return cuenta == null ? "" : cuenta.trim().toLowerCase();
    }

    private static class Intentos {
        private int fallos;
        private Instant bloqueadoHasta = Instant.EPOCH;
    }
}

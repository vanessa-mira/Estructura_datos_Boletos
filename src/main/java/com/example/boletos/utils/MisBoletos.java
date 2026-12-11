package com.example.boletos.utils;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

/**
 * Recuerda los folios que compro el cliente (no tiene cuenta) para mostrarle "Mis boletos".
 * Se guardan en la sesion y tambien en una cookie del navegador, asi no se pierden
 * aunque cierre la pagina.
 */
public final class MisBoletos {
    private static final String NOMBRE = "misBoletos";
    private static final String SEPARADOR = ".";
    private static final int MAXIMO = 50;                  // folios que se recuerdan
    private static final int DURACION = 60 * 60 * 24 * 60; // 60 dias, en segundos

    private MisBoletos() {
    }

    /** Folios guardados, del mas antiguo al mas reciente, sin repetir. */
    @SuppressWarnings("unchecked")
    public static List<String> leer(HttpServletRequest request) {
        List<String> folios = new ArrayList<>();
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(NOMBRE) instanceof List) {
            for (String f : (List<String>) session.getAttribute(NOMBRE)) {
                agregarSinRepetir(folios, f);
            }
        }
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if (NOMBRE.equals(c.getName()) && c.getValue() != null) {
                    for (String f : c.getValue().split("\\.")) {
                        agregarSinRepetir(folios, f);
                    }
                }
            }
        }
        return folios;
    }

    /** Agrega los folios de una compra a la lista del cliente (sesion + cookie). */
    public static void agregar(HttpServletRequest request, HttpServletResponse response, List<String> nuevos) {
        List<String> folios = leer(request);
        for (String f : nuevos) {
            agregarSinRepetir(folios, f);
        }
        while (folios.size() > MAXIMO) {
            folios.remove(0); // se olvida el mas viejo
        }
        request.getSession().setAttribute(NOMBRE, folios);

        Cookie cookie = new Cookie(NOMBRE, String.join(SEPARADOR, folios));
        cookie.setMaxAge(DURACION);
        cookie.setHttpOnly(true);
        String ctx = request.getContextPath();
        cookie.setPath(ctx.isEmpty() ? "/" : ctx);
        response.addCookie(cookie);
    }

    /** Cuantos boletos tiene guardados (para el contador del menu). */
    public static int cuantos(HttpServletRequest request) {
        return leer(request).size();
    }

    private static void agregarSinRepetir(List<String> folios, String folio) {
        if (folio == null) return;
        String f = folio.trim().toUpperCase();
        if (f.matches("BUS-\\d{6}") && !folios.contains(f)) {
            folios.add(f);
        }
    }
}

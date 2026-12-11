package com.example.boletos.utils;

import com.example.boletos.model.models.TipoPasajero;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Utilidades pequenas compartidas por los servlets. */
public final class Util {
    /** Maximo de boletos que se pueden comprar en una sola compra. */
    public static final int MAX_PASAJEROS = 9;

    private Util() {
    }

    public static int entero(String texto, int porDefecto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            return porDefecto;
        }
    }

    public static LocalDate fecha(String texto) {
        try {
            return LocalDate.parse(texto.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalTime hora(String texto) {
        try {
            return LocalTime.parse(texto.trim());
        } catch (Exception e) {
            return null;
        }
    }

    /** Nombre de persona: solo letras, espacios, punto, apostrofe y guion (3 a 80 caracteres). */
    public static boolean nombreValido(String nombre) {
        return nombre != null && nombre.matches("^[\\p{L} .'-]{3,80}$");
    }

    /**
     * Revisa el nombre completo de un pasajero.
     * @return el mensaje de error, o null si el nombre esta bien
     */
    public static String errorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "Escribe el nombre completo.";
        }
        if (nombre.length() < 3 || nombre.length() > 80) {
            return "El nombre debe tener entre 3 y 80 letras.";
        }
        if (!nombreValido(nombre)) {
            return "El nombre solo puede llevar letras y espacios (sin números ni símbolos).";
        }
        if (nombre.trim().split("\\s+").length < 2) {
            return "Escribe nombre y apellido (por ejemplo: Ana López).";
        }
        return null;
    }

    /**
     * Revisa que la edad sea un numero valido y que corresponda al tipo de pasajero.
     * @return el mensaje de error, o null si la edad esta bien
     */
    public static String errorEdad(String edadTexto, TipoPasajero tipo) {
        if (edadTexto == null || edadTexto.isBlank()) {
            return "Escribe la edad.";
        }
        int edad = entero(edadTexto, -1);
        if (edad < 0 || edad > 120) {
            return "La edad debe ser un número entre 0 y 120.";
        }
        return switch (tipo) {
            case NINO -> edad > 12 ? "Un boleto de Niño es para menores de 13 años (escribiste " + edad + ")." : null;
            case ADULTO_MAYOR -> edad < 60 ? "Un boleto de Tercera edad es desde los 60 años (escribiste " + edad + ")." : null;
            case ESTUDIANTE -> edad < 6 ? "Un boleto de Estudiante es desde los 6 años (escribiste " + edad + ")." : null;
            case GENERAL -> edad < 13 ? "Un boleto General es desde los 13 años; para menores elige Niño en el inicio." : null;
        };
    }

    /**
     * Lee adultos / estudiantes / ninos / mayores (0 a 9) del request y los deja como
     * atributos junto con "total". Si no viene nadie, deja 1 adulto.
     */
    public static void cargarCantidades(HttpServletRequest req) {
        int adultos = Math.max(0, Math.min(MAX_PASAJEROS, entero(req.getParameter("adultos"), 1)));
        int estudiantes = Math.max(0, Math.min(MAX_PASAJEROS, entero(req.getParameter("estudiantes"), 0)));
        int ninos = Math.max(0, Math.min(MAX_PASAJEROS, entero(req.getParameter("ninos"), 0)));
        int mayores = Math.max(0, Math.min(MAX_PASAJEROS, entero(req.getParameter("mayores"), 0)));
        if (adultos + estudiantes + ninos + mayores == 0) {
            adultos = 1;
        }
        req.setAttribute("adultos", adultos);
        req.setAttribute("estudiantes", estudiantes);
        req.setAttribute("ninos", ninos);
        req.setAttribute("mayores", mayores);
        req.setAttribute("total", adultos + estudiantes + ninos + mayores);
    }

    /**
     * Tipo de cada pasajero, en el orden en que se eligieron en el inicio:
     * primero los generales, luego estudiantes, ninos y al final tercera edad.
     * Se usa despues de cargarCantidades().
     */
    public static List<TipoPasajero> tiposPasajeros(HttpServletRequest req) {
        List<TipoPasajero> lista = new ArrayList<>();
        agregarVarios(lista, TipoPasajero.GENERAL, (int) req.getAttribute("adultos"));
        agregarVarios(lista, TipoPasajero.ESTUDIANTE, (int) req.getAttribute("estudiantes"));
        agregarVarios(lista, TipoPasajero.NINO, (int) req.getAttribute("ninos"));
        agregarVarios(lista, TipoPasajero.ADULTO_MAYOR, (int) req.getAttribute("mayores"));
        return lista;
    }

    private static void agregarVarios(List<TipoPasajero> lista, TipoPasajero tipo, int cuantos) {
        for (int i = 0; i < cuantos; i++) {
            lista.add(tipo);
        }
    }

    /** "&adultos=1&estudiantes=0&ninos=0&mayores=0" para armar URLs (despues de cargarCantidades). */
    public static String paramsPasajeros(HttpServletRequest req) {
        return "&adultos=" + req.getAttribute("adultos")
                + "&estudiantes=" + req.getAttribute("estudiantes")
                + "&ninos=" + req.getAttribute("ninos")
                + "&mayores=" + req.getAttribute("mayores");
    }

    public static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    /** Mensajes "flash": se guardan en la sesion y se muestran una sola vez en la siguiente pagina. */
    public static void ok(HttpServletRequest req, String mensaje) {
        req.getSession().setAttribute("flashOk", mensaje);
    }

    public static void error(HttpServletRequest req, String mensaje) {
        req.getSession().setAttribute("flashError", mensaje);
    }
}

package com.example.boletos.controller;

import com.example.boletos.model.dao.AutobusDao;
import com.example.boletos.model.dao.CorridaDao;
import com.example.boletos.model.dao.RutaDao;
import com.example.boletos.model.models.Autobus;
import com.example.boletos.model.models.Corrida;
import com.example.boletos.model.models.Ruta;
import com.example.boletos.utils.AsientoVista;
import com.example.boletos.utils.Util;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Corridas. Publico: action=inicio (buscador), buscar (resultados) y asientos (mapa del camion).
 * Administrador: action=gestion (lista), POST programar / cancelar.
 */
@WebServlet(name = "CorridaServlet", value = "/corrida")
public class CorridaServlet extends HttpServlet {
    private final CorridaDao corridaDao = new CorridaDao();
    private final RutaDao rutaDao = new RutaDao();
    private final AutobusDao autobusDao = new AutobusDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = Util.texto(request.getParameter("action"));

        switch (action) {
            case "buscar" -> buscar(request, response);
            case "asientos" -> asientos(request, response);
            case "gestion" -> {
                request.setAttribute("corridas", corridaDao.getProximas(60));
                request.setAttribute("rutas", rutaDao.getAll());
                request.setAttribute("autobuses", autobusDao.getAll());
                request.setAttribute("hoy", LocalDate.now().toString());
                request.getRequestDispatcher("corridas.jsp").forward(request, response);
            }
            default -> mostrarInicio(request, response);
        }
    }

    /** Pantalla de inicio (buscador). Si hubo error en la busqueda, conserva lo que se habia elegido. */
    private void mostrarInicio(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("ciudades", rutaDao.getCiudades());
        request.setAttribute("hoy", LocalDate.now().toString());
        request.setAttribute("salidas", corridaDao.getProximas(1000));
        request.getRequestDispatcher("inicio.jsp").forward(request, response);
    }

    /** Funcion 1: consultar corridas disponibles. */
    private void buscar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Si algo esta mal, se queda en el inicio con el mensaje y con lo que ya se habia elegido
        List<String> errores = validarBusqueda(request);
        if (!errores.isEmpty()) {
            request.setAttribute("error", "Revisa tu búsqueda:");
            request.setAttribute("errores", errores);
            mostrarInicio(request, response);
            return;
        }
        Util.cargarCantidades(request);
        String orden = Util.texto(request.getParameter("orden"));
        request.setAttribute("corridas", corridaDao.buscar(
                request.getParameter("origen"),
                request.getParameter("destino"),
                Util.fecha(Util.texto(request.getParameter("fecha"))),
                Util.hora(Util.texto(request.getParameter("hora"))),
                orden));
        request.setAttribute("orden", orden);
        request.getRequestDispatcher("resultados.jsp").forward(request, response);
    }

    /** Revisa los datos del buscador. Regresa la lista de errores (vacia si todo esta bien). */
    private List<String> validarBusqueda(HttpServletRequest request) {
        List<String> errores = new ArrayList<>();
        String origen = Util.texto(request.getParameter("origen"));
        String destino = Util.texto(request.getParameter("destino"));
        String fechaTxt = Util.texto(request.getParameter("fecha"));
        LocalDate fecha = Util.fecha(fechaTxt);

        if (origen.isEmpty()) errores.add("Elige la ciudad de origen.");
        if (destino.isEmpty()) errores.add("Elige la ciudad de destino.");
        if (!origen.isEmpty() && origen.equalsIgnoreCase(destino)) {
            errores.add("El origen y el destino no pueden ser la misma ciudad.");
        }
        if (fechaTxt.isEmpty()) {
            errores.add("Elige la fecha de salida.");
        } else if (fecha == null) {
            errores.add("La fecha no es válida.");
        } else if (fecha.isBefore(LocalDate.now())) {
            errores.add("La fecha de salida no puede ser anterior a hoy.");
        }

        int adultos = Util.entero(request.getParameter("adultos"), 0);
        int estudiantes = Util.entero(request.getParameter("estudiantes"), 0);
        int ninos = Util.entero(request.getParameter("ninos"), 0);
        int mayores = Util.entero(request.getParameter("mayores"), 0);
        int total = adultos + estudiantes + ninos + mayores;
        if (adultos < 0 || estudiantes < 0 || ninos < 0 || mayores < 0) {
            errores.add("Las cantidades de pasajeros no pueden ser negativas.");
        } else if (total == 0) {
            errores.add("Agrega al menos un pasajero (General, Estudiante, Niño o Tercera edad).");
        } else if (total > Util.MAX_PASAJEROS) {
            errores.add("Puedes comprar máximo " + Util.MAX_PASAJEROS + " boletos por compra (elegiste " + total + ").");
        }
        if (ninos > 0 && adultos + estudiantes + mayores == 0) {
            errores.add("Los niños no pueden viajar solos: agrega al menos un pasajero General, Estudiante o Tercera edad.");
        }
        return errores;
    }

    /** Funcion 2: mapa de asientos (recorre la MATRIZ de la corrida). */
    private void asientos(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Corrida corrida = corridaDao.getById(Util.entero(request.getParameter("idCorrida"), -1));
        if (corrida == null || !corrida.isVendible()) {
            BoletoServlet.mostrarAviso(request, response, "Esta corrida ya no está disponible",
                    "El viaje que elegiste ya salió o fue cancelado. Regresa y elige otro horario.");
            return;
        }
        mostrarAsientos(request, response, corrida);
    }

    /** Dibuja el mapa de asientos. Tambien lo usa la lista de espera cuando hay un error. */
    static void mostrarAsientos(HttpServletRequest request, HttpServletResponse response, Corrida corrida)
            throws ServletException, IOException {
        Util.cargarCantidades(request);
        request.setAttribute("corrida", corrida);
        request.setAttribute("filas", AsientoVista.construir(corrida, -1));
        request.getRequestDispatcher("asientos.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = Util.texto(request.getParameter("action"));

        if ("cancelar".equals(action)) {
            Corrida c = corridaDao.getById(Util.entero(request.getParameter("id"), -1));
            if (c == null) {
                Util.error(request, "La corrida no existe.");
            } else {
                c.setCancelada(true);
                corridaDao.update(c);
                Util.ok(request, "Corrida cancelada: ya no aparece en las búsquedas.");
            }
        } else if ("programar".equals(action)) {
            programar(request);
        }
        response.sendRedirect(request.getContextPath() + "/corrida?action=gestion");
    }

    private void programar(HttpServletRequest request) {
        Ruta ruta = rutaDao.getById(Util.entero(request.getParameter("ruta"), -1));
        String numero = Util.texto(request.getParameter("autobus"));
        Autobus autobus = numero.isEmpty() ? null : autobusDao.getById(numero);
        LocalDate fecha = Util.fecha(Util.texto(request.getParameter("fecha")));
        LocalTime hora = Util.hora(Util.texto(request.getParameter("hora")));

        if (ruta == null || autobus == null || fecha == null || hora == null) {
            Util.error(request, "Selecciona ruta, autobús, fecha y hora.");
        } else if (LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            Util.error(request, "La salida debe ser en el futuro.");
        } else if (corridaDao.hayChoque(autobus.getNumeroEconomico(), fecha, hora)) {
            Util.error(request, "Ese autobús ya tiene una corrida a esa fecha y hora.");
        } else {
            corridaDao.create(new Corrida(0, ruta, autobus, fecha, hora));
            Util.ok(request, "Corrida programada.");
        }
    }
}

package com.example.boletos.controller;

import com.example.boletos.model.dao.CorridaDao;
import com.example.boletos.model.dao.ListaEsperaDao;
import com.example.boletos.model.models.Corrida;
import com.example.boletos.model.models.Pasajero;
import com.example.boletos.model.models.TipoPasajero;
import com.example.boletos.utils.Util;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Anota a una persona en la COLA de espera de una corrida llena (publico).
 * Si hay un error se queda en la misma pantalla, con el mensaje y lo que se escribio.
 */
@WebServlet(name = "ListaEsperaServlet", value = "/espera")
public class ListaEsperaServlet extends HttpServlet {
    private final ListaEsperaDao dao = new ListaEsperaDao();
    private final CorridaDao corridaDao = new CorridaDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        int idCorrida = Util.entero(request.getParameter("idCorrida"), -1);
        Corrida corrida = corridaDao.getById(idCorrida);
        if (corrida == null || !corrida.isVendible()) {
            BoletoServlet.mostrarAviso(request, response, "Esta corrida ya no está disponible",
                    "El viaje que elegiste ya salió o fue cancelado. Regresa y elige otro horario.");
            return;
        }

        String nombre = Util.texto(request.getParameter("nombre"));
        String edadTxt = Util.texto(request.getParameter("edad"));
        TipoPasajero tipo;
        try {
            tipo = TipoPasajero.valueOf(Util.texto(request.getParameter("tipo")));
        } catch (IllegalArgumentException e) {
            tipo = TipoPasajero.GENERAL;
        }

        // Juntar todos los errores para decirle al usuario exactamente que corregir
        List<String> errores = new ArrayList<>();
        String errorNombre = Util.errorNombre(nombre);
        String errorEdad = Util.errorEdad(edadTxt, tipo);
        if (errorNombre != null) errores.add(errorNombre);
        if (errorEdad != null) errores.add(errorEdad);

        if (errores.isEmpty()) {
            try {
                int posicion = dao.encolar(idCorrida, new Pasajero(nombre, Util.entero(edadTxt, 0), tipo));
                Util.ok(request, nombre + " quedó registrado(a) en la lista de espera, posición " + posicion
                        + ". Si se libera un asiento, se le asignará automáticamente por orden de llegada.");
                response.sendRedirect(request.getContextPath() + "/corrida?action=asientos&idCorrida=" + idCorrida);
                return;
            } catch (IllegalStateException e) {
                errores.add(e.getMessage());
            }
        }
        request.setAttribute("error", "No pudimos anotarte en la lista de espera:");
        request.setAttribute("errores", errores);
        request.setAttribute("errorNombre", errorNombre);
        request.setAttribute("errorEdad", errorEdad);
        CorridaServlet.mostrarAsientos(request, response, corrida);
    }
}

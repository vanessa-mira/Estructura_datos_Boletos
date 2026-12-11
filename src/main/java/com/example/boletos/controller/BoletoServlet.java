package com.example.boletos.controller;

import com.example.boletos.estructuras.Ordenamiento;
import com.example.boletos.model.dao.BoletoDao;
import com.example.boletos.model.dao.CorridaDao;
import com.example.boletos.model.models.*;
import com.example.boletos.utils.AsientoVista;
import com.example.boletos.utils.FilaPasajero;
import com.example.boletos.utils.MisBoletos;
import com.example.boletos.utils.Util;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Boletos (publico, el cliente no necesita cuenta).
 * GET : (sin action) consultar por folio o nombre | comprar (datos de pasajeros) | modificar
 *       | gracias (despues de comprar) | mis (resumen del cliente) | historial (solo administrador)
 * POST: comprar | cancelar | modificar
 */
@WebServlet(name = "BoletoServlet", value = "/boleto")
public class BoletoServlet extends HttpServlet {
    /** Boletos por pagina en el historial del administrador. */
    private static final int POR_PAGINA = 10;

    private final BoletoDao boletoDao = new BoletoDao();
    private final CorridaDao corridaDao = new CorridaDao();

    // ------------------------------------------------------------------ GET

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = Util.texto(request.getParameter("action"));

        switch (action) {
            case "comprar" -> {
                if (!prepararCompra(request, response)) return;
                // El tipo de cada pasajero ya se eligio en el inicio: aqui solo se piden nombre y edad
                request.setAttribute("filas", armarFilas(request, null, null));
                mostrarCompra(request, response);
            }
            case "modificar" -> mostrarModificar(request, response);
            case "gracias" -> gracias(request, response);
            case "mis" -> misBoletos(request, response);
            case "historial" -> historial(request, response);
            default -> consultar(request, response);
        }
    }

    /** Funcion 4: consultar boleto por folio o por nombre. */
    private void consultar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String folio = Util.texto(request.getParameter("folio"));
        String nombre = Util.texto(request.getParameter("nombre"));
        List<Boleto> boletos = new ArrayList<>();
        boolean busco = false;

        if (!folio.isEmpty()) {
            busco = true;
            for (String f : folio.split(",")) {
                Boleto b = boletoDao.getById(f);   // busqueda binaria por folio
                if (b != null) boletos.add(b);
            }
        } else if (!nombre.isEmpty()) {
            busco = true;
            boletos = boletoDao.buscarPorNombre(nombre);
        }
        request.setAttribute("boletos", boletos);
        request.setAttribute("busco", busco);
        request.getRequestDispatcher("consultarBoleto.jsp").forward(request, response);
    }

    /** Pantalla de agradecimiento despues de comprar: muestra los boletos recien comprados. */
    private void gracias(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Boleto> boletos = boletosPorFolios(Util.texto(request.getParameter("folio")).split(","));
        if (boletos.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/boleto?action=mis");
            return;
        }
        double total = 0;
        for (Boleto b : boletos) total += b.getPrecioPagado();
        request.setAttribute("boletos", boletos);
        request.setAttribute("totalPagado", total);
        request.getRequestDispatcher("gracias.jsp").forward(request, response);
    }

    /** Resumen de los boletos que compro el cliente (se recuerdan en su navegador). */
    private void misBoletos(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> folios = MisBoletos.leer(request);
        List<Boleto> boletos = boletosPorFolios(folios.toArray(new String[0]));
        // El mas reciente primero
        Ordenamiento.mergeSort(boletos, Comparator.comparing(Boleto::getFolio).reversed());

        int vigentes = 0, cancelados = 0;
        double pagado = 0;
        Boleto proximo = null;
        for (Boleto b : boletos) {
            if (b.isVigente()) {
                vigentes++;
                pagado += b.getPrecioPagado();
                if (b.getCorrida().isVendible()
                        && (proximo == null || b.getCorrida().getSalida().isBefore(proximo.getCorrida().getSalida()))) {
                    proximo = b;
                }
            } else {
                cancelados++;
                pagado += b.getPrecioPagado() - b.getReembolso();
            }
        }
        request.setAttribute("boletos", boletos);
        request.setAttribute("vigentes", vigentes);
        request.setAttribute("cancelados", cancelados);
        request.setAttribute("pagado", pagado);
        request.setAttribute("proximo", proximo);
        request.getRequestDispatcher("misBoletos.jsp").forward(request, response);
    }

    /** Historial de todos los boletos vendidos (administrador), con filtros y paginas. */
    private void historial(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String texto = Util.texto(request.getParameter("q"));
        String estado = Util.texto(request.getParameter("estado"));
        String buscado = CorridaDao.normalizar(texto);

        List<Boleto> todos = boletoDao.getAll();
        List<Boleto> filtrados = new ArrayList<>();
        int activos = 0, modificados = 0, cancelados = 0;
        double vendido = 0, reembolsado = 0;
        for (Boleto b : todos) {
            switch (b.getEstado()) {
                case ACTIVO -> activos++;
                case MODIFICADO -> modificados++;
                case CANCELADO -> cancelados++;
            }
            vendido += b.getPrecioPagado();
            reembolsado += b.getReembolso();

            boolean coincideEstado = estado.isEmpty() || b.getEstado().name().equals(estado);
            boolean coincideTexto = buscado.isEmpty()
                    || b.getFolio().toLowerCase().contains(buscado)
                    || CorridaDao.normalizar(b.getPasajero().getNombre()).contains(buscado)
                    || CorridaDao.normalizar(b.getCorrida().getRuta().getNombre()).contains(buscado);
            if (coincideEstado && coincideTexto) {
                filtrados.add(b);
            }
        }
        // MERGE SORT: lo mas reciente primero (por fecha de venta y luego por folio)
        Ordenamiento.mergeSort(filtrados, Comparator.comparing(Boleto::getFechaVenta)
                .thenComparing(Boleto::getFolio).reversed());

        int paginas = Math.max(1, (filtrados.size() + POR_PAGINA - 1) / POR_PAGINA);
        int pagina = Math.max(1, Math.min(paginas, Util.entero(request.getParameter("pagina"), 1)));
        int desde = (pagina - 1) * POR_PAGINA;
        int hasta = Math.min(filtrados.size(), desde + POR_PAGINA);

        request.setAttribute("boletos", filtrados.subList(desde, hasta));
        request.setAttribute("encontrados", filtrados.size());
        request.setAttribute("pagina", pagina);
        request.setAttribute("paginas", paginas);
        request.setAttribute("totalBoletos", todos.size());
        request.setAttribute("activos", activos);
        request.setAttribute("modificados", modificados);
        request.setAttribute("cancelados", cancelados);
        request.setAttribute("vendido", vendido);
        request.setAttribute("reembolsado", reembolsado);
        request.setAttribute("estados", EstadoBoleto.values());
        request.getRequestDispatcher("historial.jsp").forward(request, response);
    }

    private void mostrarModificar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Boleto boleto = boletoDao.getById(request.getParameter("folio"));
        if (boleto == null || !boleto.isVigente() || !boleto.getCorrida().isVendible()) {
            mostrarAviso(request, response, "Este boleto no se puede modificar",
                    boleto == null ? "No encontramos ese folio. Revisa que esté bien escrito."
                            : "El boleto está cancelado o su viaje ya salió.");
            return;
        }
        // Corridas de la misma ruta a las que se puede cambiar
        List<Corrida> opciones = new ArrayList<>();
        for (Corrida c : corridaDao.getAll()) {
            if (c.isVendible() && c.getRuta().getIdRuta() == boleto.getCorrida().getRuta().getIdRuta()
                    && (c == boleto.getCorrida() || c.getLibres() > 0)) {
                opciones.add(c);
            }
        }
        Corrida elegida = corridaDao.getById(Util.entero(request.getParameter("idCorrida"), boleto.getCorrida().getId()));
        if (elegida == null || !opciones.contains(elegida)) {
            elegida = boleto.getCorrida();
        }
        request.setAttribute("boleto", boleto);
        request.setAttribute("opciones", opciones);
        request.setAttribute("elegida", elegida);
        request.setAttribute("filas", AsientoVista.construir(elegida, elegida == boleto.getCorrida() ? boleto.getAsiento() : -1));
        request.getRequestDispatcher("modificar.jsp").forward(request, response);
    }

    // ------------------------------------------------------------------ POST

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = Util.texto(request.getParameter("action"));

        switch (action) {
            case "comprar" -> comprar(request, response);
            case "cancelar" -> cancelar(request, response);
            case "modificar" -> modificar(request, response);
            default -> response.sendRedirect(request.getContextPath() + "/boleto");
        }
    }

    /**
     * Funcion 3: valida los datos de TODOS los pasajeros y compra los boletos.
     * Si algo esta mal se queda en la misma pantalla y marca en rojo que corregir.
     */
    private void comprar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!prepararCompra(request, response)) return;
        Corrida corrida = (Corrida) request.getAttribute("corrida");
        @SuppressWarnings("unchecked")
        List<Integer> asientos = (List<Integer>) request.getAttribute("asientos");

        String[] nombres = new String[asientos.size()];
        String[] edades = new String[asientos.size()];
        for (int i = 0; i < asientos.size(); i++) {
            nombres[i] = Util.texto(request.getParameter("nombre_" + i));
            edades[i] = Util.texto(request.getParameter("edad_" + i));
        }
        List<FilaPasajero> filas = armarFilas(request, nombres, edades);

        // 1) Revisar cada pasajero y juntar todos los errores
        List<String> errores = new ArrayList<>();
        boolean hayNino = false, hayAdulto = false;
        for (FilaPasajero f : filas) {
            f.setErrorNombre(Util.errorNombre(f.getNombre()));
            f.setErrorEdad(Util.errorEdad(f.getEdad(), f.getTipo()));
            if (f.getErrorNombre() != null) errores.add("Asiento " + f.getAsiento() + ": " + f.getErrorNombre());
            if (f.getErrorEdad() != null) errores.add("Asiento " + f.getAsiento() + ": " + f.getErrorEdad());
            if (f.getTipo() == TipoPasajero.NINO) hayNino = true;
            if (Util.entero(f.getEdad(), -1) >= 18) hayAdulto = true;
        }
        // 2) Regla del grupo: un nino no puede viajar sin un adulto
        if (hayNino && !hayAdulto && errores.isEmpty()) {
            errores.add("Los niños deben viajar acompañados de al menos un adulto de 18 años o más.");
        }
        if (!errores.isEmpty()) {
            request.setAttribute("error", "No pudimos completar la compra. Corrige lo siguiente:");
            request.setAttribute("errores", errores);
            request.setAttribute("filas", filas);
            mostrarCompra(request, response);
            return;
        }

        List<Pasajero> pasajeros = new ArrayList<>();
        for (FilaPasajero f : filas) {
            pasajeros.add(new Pasajero(f.getNombre(), Util.entero(f.getEdad(), 0), f.getTipo()));
        }

        Usuario usuario = (Usuario) request.getSession().getAttribute("usuario");
        String vendedor = usuario == null ? "Web (cliente)" : usuario.getUsuario();
        try {
            List<Boleto> vendidos = boletoDao.comprar(corrida.getId(), asientos, pasajeros, vendedor);
            List<String> folios = new ArrayList<>();
            for (Boleto b : vendidos) folios.add(b.getFolio());
            MisBoletos.agregar(request, response, folios);   // para "Mis boletos"
            response.sendRedirect(request.getContextPath() + "/boleto?action=gracias&folio=" + String.join(",", folios));
        } catch (IllegalStateException e) {
            // Otro cliente gano el asiento mientras se llenaba el formulario: elegir otro
            Util.error(request, e.getMessage());
            response.sendRedirect(urlAsientos(request, corrida.getId()));
        }
    }

    /** Funcion 6: cancelar boleto (libera el asiento y atiende la cola de espera). */
    private void cancelar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String folio = Util.texto(request.getParameter("folio"));
        try {
            ResultadoCancelacion r = boletoDao.cancelar(folio);
            String msg = String.format("Boleto %s cancelado. Reembolso: $%.2f.", folio, r.getCancelado().getReembolso());
            if (r.getAsignadoDeEspera() != null) {
                msg += " El asiento " + r.getAsignadoDeEspera().getAsiento() + " se asignó a "
                        + r.getAsignadoDeEspera().getPasajero().getNombre()
                        + " de la lista de espera (folio " + r.getAsignadoDeEspera().getFolio() + ").";
            }
            Util.ok(request, msg);
        } catch (IllegalStateException e) {
            Util.error(request, e.getMessage());
        }
        // Regresa a la pantalla desde donde se cancelo (mis boletos, historial o consulta)
        String volver = Util.texto(request.getParameter("volver"));
        boolean volverSeguro = volver.startsWith("/") && !volver.startsWith("//") && !volver.contains("\\");
        response.sendRedirect(request.getContextPath() + (volverSeguro ? volver
                : "/boleto?folio=" + URLEncoder.encode(folio, StandardCharsets.UTF_8)));
    }

    /** Funcion 5: modificar asiento y/o corrida. */
    private void modificar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String folio = Util.texto(request.getParameter("folio"));
        int idCorrida = Util.entero(request.getParameter("idCorrida"), -1);
        int asiento = Util.entero(request.getParameter("asiento"), -1);
        try {
            if (asiento < 1) {
                throw new IllegalStateException("Elige el nuevo asiento en el mapa antes de guardar.");
            }
            boletoDao.modificar(folio, idCorrida, asiento);
            Util.ok(request, "Boleto " + folio + " actualizado correctamente.");
            response.sendRedirect(request.getContextPath() + "/boleto?folio=" + URLEncoder.encode(folio, StandardCharsets.UTF_8));
        } catch (IllegalStateException e) {
            Util.error(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/boleto?action=modificar&folio="
                    + URLEncoder.encode(folio, StandardCharsets.UTF_8) + "&idCorrida=" + idCorrida);
        }
    }

    // ------------------------------------------------------------------ apoyo

    private void mostrarCompra(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        @SuppressWarnings("unchecked")
        List<FilaPasajero> filas = (List<FilaPasajero>) request.getAttribute("filas");
        double total = 0;
        for (FilaPasajero f : filas) total += f.getPrecio();
        request.setAttribute("totalPagar", total);
        request.getRequestDispatcher("comprar.jsp").forward(request, response);
    }

    /** Una fila por asiento, con el tipo de pasajero que se eligio en el inicio y su precio. */
    private List<FilaPasajero> armarFilas(HttpServletRequest request, String[] nombres, String[] edades) {
        Corrida corrida = (Corrida) request.getAttribute("corrida");
        @SuppressWarnings("unchecked")
        List<Integer> asientos = (List<Integer>) request.getAttribute("asientos");
        List<TipoPasajero> tipos = Util.tiposPasajeros(request);
        List<FilaPasajero> filas = new ArrayList<>();
        for (int i = 0; i < asientos.size(); i++) {
            TipoPasajero tipo = tipos.get(i);
            filas.add(new FilaPasajero(asientos.get(i),
                    nombres == null ? "" : nombres[i],
                    edades == null ? "" : edades[i],
                    tipo, corrida.getRuta().precioPara(tipo)));
        }
        return filas;
    }

    /** Busca cada folio (busqueda binaria) y regresa los que existan, sin repetir. */
    private List<Boleto> boletosPorFolios(String[] folios) {
        List<Boleto> boletos = new ArrayList<>();
        for (String f : folios) {
            Boleto b = boletoDao.getById(f);
            if (b != null && !boletos.contains(b)) boletos.add(b);
        }
        return boletos;
    }

    private List<Integer> asientosElegidos(HttpServletRequest request) {
        List<Integer> asientos = new ArrayList<>();
        String[] valores = request.getParameterValues("asientos");
        if (valores != null) {
            for (String v : valores) {
                int n = Util.entero(v, -1);
                if (n > 0 && !asientos.contains(n)) asientos.add(n);
            }
        }
        return asientos;
    }

    private String urlAsientos(HttpServletRequest request, int idCorrida) {
        return request.getContextPath() + "/corrida?action=asientos&idCorrida=" + idCorrida
                + Util.paramsPasajeros(request);
    }

    /** Pantalla de aviso con botones para regresar (en lugar de mandar al inicio sin explicar). */
    static void mostrarAviso(HttpServletRequest request, HttpServletResponse response, String titulo, String mensaje)
            throws ServletException, IOException {
        request.setAttribute("avisoTitulo", titulo);
        request.setAttribute("avisoMensaje", mensaje);
        request.getRequestDispatcher("aviso.jsp").forward(request, response);
    }

    /**
     * Lee corrida, cantidades y asientos.
     * - Si la corrida ya no existe: muestra un aviso con botones para regresar.
     * - Si faltan o sobran asientos, o alguno se ocupo: regresa al mapa con el mensaje.
     */
    private boolean prepararCompra(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Corrida corrida = corridaDao.getById(Util.entero(request.getParameter("idCorrida"), -1));
        if (corrida == null || !corrida.isVendible()) {
            mostrarAviso(request, response, "Esta corrida ya no está disponible",
                    "El viaje que elegiste ya salió o fue cancelado. Regresa y elige otro horario.");
            return false;
        }
        Util.cargarCantidades(request);
        request.setAttribute("corrida", corrida);
        List<Integer> asientos = asientosElegidos(request);
        int total = (int) request.getAttribute("total");

        List<Integer> ocupados = new ArrayList<>();
        for (int a : asientos) {
            if (!corrida.getMapa().estaLibre(a)) ocupados.add(a);
        }
        if (asientos.size() != total || !ocupados.isEmpty()) {
            String msg;
            if (!ocupados.isEmpty()) {
                String lista = ocupados.toString().replace("[", "").replace("]", "");
                msg = ocupados.size() == 1
                        ? "El asiento " + lista + " ya fue ocupado por otra persona. Elige otro."
                        : "Los asientos " + lista + " ya fueron ocupados por otras personas. Elige otros.";
            } else if (asientos.size() < total) {
                msg = "Elegiste " + asientos.size() + " asiento(s), pero son " + total
                        + " pasajero(s). Elige exactamente " + total + ".";
            } else {
                msg = "Elegiste " + asientos.size() + " asientos, pero solo son " + total + " pasajero(s).";
            }
            Util.error(request, msg);
            response.sendRedirect(urlAsientos(request, corrida.getId()));
            return false;
        }
        request.setAttribute("asientos", asientos);
        return true;
    }
}

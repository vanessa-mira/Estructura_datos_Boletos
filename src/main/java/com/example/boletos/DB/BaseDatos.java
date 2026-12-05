package com.example.boletos.DB;

import com.example.boletos.estructuras.ListaSimple;
import com.example.boletos.model.models.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Random;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * "Base de datos" en memoria (reemplaza a OracleConnectApp del proyecto de eventos).
 * No usa SQL: cada "tabla" es una estructura de datos propia (ListaSimple), y dentro
 * de cada Corrida viven la MATRIZ de asientos (MapaAsientos) y la COLA de espera.
 * Es un singleton: todos los DAO comparten la misma instancia.
 */
public final class BaseDatos {
    /** Candado para que dos peticiones no modifiquen los datos al mismo tiempo. */
    public static final Object LOCK = new Object();

    private static final BaseDatos INSTANCIA = new BaseDatos();

    public static BaseDatos getInstance() {
        return INSTANCIA;
    }

    public final ListaSimple<Ruta> rutas = new ListaSimple<>();
    public final ListaSimple<Autobus> autobuses = new ListaSimple<>();
    public final ListaSimple<Corrida> corridas = new ListaSimple<>();
    public final ListaSimple<Boleto> boletos = new ListaSimple<>();
    public final ListaSimple<Usuario> usuarios = new ListaSimple<>();

    private int sigRuta = 1;
    private int sigCorrida = 1;
    private int sigUsuario = 1;
    private int sigFolio = 1;

    private BaseDatos() {
        boolean hayMySQL = Persistencia.iniciar();
        try {
            if (hayMySQL && !Persistencia.estaVacia()) {
                cargarDesdeMySQL();
                return;
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al leer MySQL: " + e.getMessage());
        }
        cargarDatosDeEjemplo();
        if (hayMySQL) {
            guardarTodoEnMySQL();
        }
    }

    public int siguienteIdRuta() { return sigRuta++; }
    public int siguienteIdCorrida() { return sigCorrida++; }
    public int siguienteIdUsuario() { return sigUsuario++; }

    /** Ocupa el asiento en la matriz, genera el folio y guarda el boleto en la lista. */
    public Boleto nuevoBoleto(Corrida corrida, int asiento, Pasajero pasajero, String vendedor) {
        String folio = String.format("BUS-%06d", sigFolio++);
        corrida.getMapa().ocupar(asiento, folio);
        Boleto boleto = new Boleto(folio, corrida, asiento, pasajero,
                corrida.getRuta().precioPara(pasajero.getTipo()), vendedor);
        boletos.agregar(boleto);
        return boleto;
    }
    /** Lee todas las tablas de MySQL y llena las listas, las matrices y las colas. */
    private void cargarDesdeMySQL() throws SQLException {
        try (Connection con = Persistencia.conectar(); Statement st = con.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT * FROM usuarios ORDER BY id")) {
                while (rs.next()) {
                    usuarios.agregar(new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("usuario"),
                            rs.getString("contrasena"), Rol.deId(rs.getInt("id_rol"))));
                    sigUsuario = Math.max(sigUsuario, rs.getInt("id") + 1);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM rutas ORDER BY id")) {
                while (rs.next()) {
                    rutas.agregar(new Ruta(rs.getInt("id"), rs.getString("origen"), rs.getString("destino"),
                            rs.getString("duracion"), rs.getDouble("precio_base")));
                    sigRuta = Math.max(sigRuta, rs.getInt("id") + 1);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM autobuses")) {
                while (rs.next()) {
                    autobuses.agregar(new Autobus(rs.getString("numero_economico"), rs.getString("placas"),
                            rs.getInt("capacidad")));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM corridas ORDER BY id")) {
                while (rs.next()) {
                    int idRuta = rs.getInt("id_ruta");
                    String numBus = rs.getString("numero_autobus");
                    Corrida c = new Corrida(rs.getInt("id"),
                            rutas.buscar(r -> r.getIdRuta() == idRuta),
                            autobuses.buscar(a -> a.getNumeroEconomico().equals(numBus)),
                            rs.getDate("fecha").toLocalDate(), rs.getTime("hora").toLocalTime());
                    c.setCancelada(rs.getBoolean("cancelada"));
                    corridas.agregar(c);
                    sigCorrida = Math.max(sigCorrida, c.getId() + 1);
                }
            }
            // ORDER BY folio: la lista queda ordenada (necesario para la busqueda binaria)
            try (ResultSet rs = st.executeQuery("SELECT * FROM boletos ORDER BY folio")) {
                while (rs.next()) {
                    int idCorrida = rs.getInt("id_corrida");
                    Corrida c = corridas.buscar(x -> x.getId() == idCorrida);
                    Pasajero p = new Pasajero(rs.getString("pasajero_nombre"), rs.getInt("pasajero_edad"),
                            TipoPasajero.valueOf(rs.getString("pasajero_tipo")));
                    Boleto b = new Boleto(rs.getString("folio"), c, rs.getInt("asiento"), p,
                            rs.getDouble("precio_pagado"), rs.getString("vendedor"),
                            rs.getTimestamp("fecha_venta").toLocalDateTime(),
                            EstadoBoleto.valueOf(rs.getString("estado")), rs.getDouble("reembolso"));
                    boletos.agregar(b);
                    if (b.isVigente()) {
                        c.getMapa().ocupar(b.getAsiento(), b.getFolio()); // se vuelve a llenar la MATRIZ
                    }
                    int numero = Integer.parseInt(b.getFolio().substring(4));
                    sigFolio = Math.max(sigFolio, numero + 1);
                }
            }
            // ORDER BY id: se respeta el orden de llegada al volver a llenar la COLA
            try (ResultSet rs = st.executeQuery("SELECT * FROM lista_espera ORDER BY id")) {
                while (rs.next()) {
                    int idCorrida = rs.getInt("id_corrida");
                    Corrida c = corridas.buscar(x -> x.getId() == idCorrida);
                    c.getListaEspera().encolar(new Pasajero(rs.getString("nombre"), rs.getInt("edad"),
                            TipoPasajero.valueOf(rs.getString("tipo"))));
                }
            }
        }
        System.out.println("[BD] Datos cargados desde MySQL: " + corridas.tamanio() + " corridas, "
                + boletos.tamanio() + " boletos.");
    }

    /** Primera vez: guarda en MySQL los datos de ejemplo que se crearon en memoria. */
    private void guardarTodoEnMySQL() {
        Persistencia.iniciarLote();
        try {
            for (Usuario u : usuarios) Persistencia.guardarUsuario(u);
            for (Ruta r : rutas) Persistencia.guardarRuta(r);
            for (Autobus a : autobuses) Persistencia.guardarAutobus(a);
            for (Corrida c : corridas) {
                Persistencia.guardarCorrida(c);
                for (Pasajero p : c.getPasajerosEnEspera()) Persistencia.encolarEspera(c.getId(), p);
            }
            for (Boleto b : boletos) Persistencia.guardarBoleto(b);
        } finally {
            Persistencia.terminarLote();
        }
        System.out.println("[BD] Datos de ejemplo guardados en MySQL.");
    }

    // ------------------------------------------------------------------
    // Datos de ejemplo para la demostracion
    // ------------------------------------------------------------------

    private void cargarDatosDeEjemplo() {
        usuarios.agregar(new Usuario(sigUsuario++, "Administrador General", "admin", "admin123", Rol.ADMINISTRADOR));
        usuarios.agregar(new Usuario(sigUsuario++, "Taquillero Demo", "taquilla", "taquilla123", Rol.VENDEDOR));

        rutas.agregar(new Ruta(sigRuta++, "Cuernavaca", "Ciudad de México", "1 h 30 min", 180));
        rutas.agregar(new Ruta(sigRuta++, "Ciudad de México", "Cuernavaca", "1 h 30 min", 180));
        rutas.agregar(new Ruta(sigRuta++, "Cuernavaca", "Acapulco", "4 h 30 min", 520));
        rutas.agregar(new Ruta(sigRuta++, "Cuernavaca", "Puebla", "3 h 15 min", 290));
        rutas.agregar(new Ruta(sigRuta++, "Cuautla", "Ciudad de México", "2 h", 210));
        rutas.agregar(new Ruta(sigRuta++, "Cuernavaca", "Cuautla", "1 h", 90));

        autobuses.agregar(new Autobus("A-101", "MOR-123-A", 40));
        autobuses.agregar(new Autobus("A-102", "MOR-456-B", 40));
        autobuses.agregar(new Autobus("A-103", "MOR-789-C", 36));
        // Microbus pequeno: se llena rapido, sirve para demostrar la lista de espera
        autobuses.agregar(new Autobus("M-201", "MOR-321-D", 8));

        LocalTime[] horas = {LocalTime.of(7, 0), LocalTime.of(10, 30), LocalTime.of(15, 0), LocalTime.of(20, 0)};
        LocalDate hoy = LocalDate.now();
        List<Ruta> listaRutas = rutas.toList();
        List<Autobus> listaBuses = autobuses.toList();
        for (int dia = 0; dia < 7; dia++) {
            for (int r = 0; r < listaRutas.size(); r++) {
                Ruta ruta = listaRutas.get(r);
                boolean esCuautla = ruta.getDestino().equals("Cuautla");
                for (int h = 0; h < horas.length; h++) {
                    if (esCuautla && h > 1) continue; // el microbus solo hace 2 salidas
                    Autobus bus = esCuautla ? listaBuses.get(3) : listaBuses.get((r + h) % 3);
                    corridas.agregar(new Corrida(sigCorrida++, ruta, bus, hoy.plusDays(dia),
                            esCuautla ? horas[h].plusHours(2) : horas[h]));
                }
            }
        }

        String[] nombres = {"Juan Pérez López", "María Hernández Ruiz", "Carlos Sánchez Díaz",
                "Ana Martínez Cruz", "Luis Ramírez Torres", "Sofía García Flores", "Miguel Ángel Reyes",
                "Laura Jiménez Vega", "Pedro Morales Silva", "Daniela Ortiz Rojas"};
        Random azar = new Random(42);
        int n = 0;
        for (Corrida c : corridas) {
            if (!c.isVendible() || c.getRuta().getDestino().equals("Cuautla")) continue;
            int cuantos = azar.nextInt(Math.max(2, c.getMapa().getCapacidad() / 2));
            for (int i = 0; i < cuantos; i++) {
                int asiento = 1 + azar.nextInt(c.getMapa().getCapacidad());
                if (!c.getMapa().estaLibre(asiento)) continue;
                nuevoBoleto(c, asiento,
                        new Pasajero(nombres[n++ % nombres.length], 18 + azar.nextInt(50), TipoPasajero.GENERAL), "taquilla");
            }
        }

        // Primera corrida vendible del microbus (Cuernavaca -> Cuautla) totalmente llena:
        // sirve para demostrar la lista de espera (cola).
        Corrida llena = corridas.buscar(c -> c.getRuta().getDestino().equals("Cuautla") && c.isVendible());
        for (int asiento = 1; asiento <= llena.getMapa().getCapacidad(); asiento++) {
            nuevoBoleto(llena, asiento,
                    new Pasajero(nombres[(n++) % nombres.length], 25 + asiento, TipoPasajero.GENERAL), "taquilla");
        }
    }
}

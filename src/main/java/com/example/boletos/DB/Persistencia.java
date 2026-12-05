package com.example.boletos.DB;

import com.example.boletos.model.models.*;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

/**
 * Conexion a MySQL con JDBC. MySQL solo sirve para GUARDAR los datos entre reinicios.
 * Mientras la app corre, todo se consulta en las estructuras (ListaSimple, MapaAsientos, Cola).
 * Si MySQL no esta disponible, la app sigue funcionando solo en memoria.
 */
public final class Persistencia {
    private static String url;
    private static String usuario;
    private static String contrasena;
    private static boolean activa;
    /** Conexion compartida mientras se guardan muchos registros de golpe (datos de ejemplo). */
    private static Connection lote;

    private Persistencia() {
    }

    /** Lee db.properties, prueba la conexion y crea las tablas si no existen. */
    static boolean iniciar() {
        try {
            Properties p = new Properties();
            try (InputStream in = Persistencia.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in == null) {
                    System.err.println("[BD] No se encontro db.properties: se trabaja solo en memoria.");
                    return false;
                }
                p.load(in);
            }
            url = p.getProperty("db.url");
            usuario = p.getProperty("db.usuario");
            contrasena = p.getProperty("db.contrasena", "");
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection con = conectar()) {
                crearTablas(con);
            }
            activa = true;
            System.out.println("[BD] Conectado a MySQL: " + url);
        } catch (Exception e) {
            activa = false;
            System.err.println("[BD] No se pudo conectar a MySQL (" + e.getMessage()
                    + "). La app sigue funcionando solo en memoria.");
        }
        return activa;
    }

    public static boolean isActiva() {
        return activa;
    }

    static Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, contrasena);
    }

    private static void crearTablas(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS usuarios ("
                    + " id INT PRIMARY KEY, nombre VARCHAR(100) NOT NULL,"
                    + " usuario VARCHAR(50) NOT NULL UNIQUE, contrasena VARCHAR(100) NOT NULL,"
                    + " id_rol INT NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS rutas ("
                    + " id INT PRIMARY KEY, origen VARCHAR(80) NOT NULL, destino VARCHAR(80) NOT NULL,"
                    + " duracion VARCHAR(30) NOT NULL, precio_base DECIMAL(10,2) NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS autobuses ("
                    + " numero_economico VARCHAR(20) PRIMARY KEY, placas VARCHAR(20) NOT NULL,"
                    + " capacidad INT NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS corridas ("
                    + " id INT PRIMARY KEY, id_ruta INT NOT NULL, numero_autobus VARCHAR(20) NOT NULL,"
                    + " fecha DATE NOT NULL, hora TIME NOT NULL, cancelada BOOLEAN NOT NULL DEFAULT FALSE,"
                    + " FOREIGN KEY (id_ruta) REFERENCES rutas(id),"
                    + " FOREIGN KEY (numero_autobus) REFERENCES autobuses(numero_economico))");
            st.execute("CREATE TABLE IF NOT EXISTS boletos ("
                    + " folio VARCHAR(20) PRIMARY KEY, id_corrida INT NOT NULL, asiento INT NOT NULL,"
                    + " pasajero_nombre VARCHAR(100) NOT NULL, pasajero_edad INT NOT NULL,"
                    + " pasajero_tipo VARCHAR(20) NOT NULL, precio_pagado DECIMAL(10,2) NOT NULL,"
                    + " estado VARCHAR(20) NOT NULL, fecha_venta DATETIME NOT NULL,"
                    + " vendedor VARCHAR(50) NOT NULL, reembolso DECIMAL(10,2) NOT NULL DEFAULT 0,"
                    + " FOREIGN KEY (id_corrida) REFERENCES corridas(id))");
            // El id AUTO_INCREMENT conserva el orden de llegada (FIFO) de la cola.
            st.execute("CREATE TABLE IF NOT EXISTS lista_espera ("
                    + " id INT AUTO_INCREMENT PRIMARY KEY, id_corrida INT NOT NULL,"
                    + " nombre VARCHAR(100) NOT NULL, edad INT NOT NULL, tipo VARCHAR(20) NOT NULL,"
                    + " FOREIGN KEY (id_corrida) REFERENCES corridas(id))");
        }
    }

    /** true si la tabla de usuarios no tiene registros (primera vez que se corre). */
    static boolean estaVacia() throws SQLException {
        try (Connection con = conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuarios")) {
            rs.next();
            return rs.getInt(1) == 0;
        }
    }

    static void iniciarLote() {
        if (!activa) return;
        try {
            lote = conectar();
            lote.setAutoCommit(false);
        } catch (SQLException e) {
            lote = null;
        }
    }

    static void terminarLote() {
        if (lote == null) return;
        try {
            lote.commit();
            lote.close();
        } catch (SQLException e) {
            System.err.println("[BD] Error al guardar los datos de ejemplo: " + e.getMessage());
        }
        lote = null;
    }

    /** Ejecuta un INSERT/UPDATE/DELETE. Si falla, solo avisa en consola. */
    private static void ejecutar(String sql, Object... params) {
        if (!activa) return;
        try {
            Connection con = lote != null ? lote : conectar();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                for (int i = 0; i < params.length; i++) {
                    ps.setObject(i + 1, params[i]);
                }
                ps.executeUpdate();
            } finally {
                if (con != lote) con.close();
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al guardar en MySQL: " + e.getMessage());
        }
    }

    public static void guardarUsuario(Usuario u) {
        ejecutar("INSERT INTO usuarios (id, nombre, usuario, contrasena, id_rol) VALUES (?,?,?,?,?)"
                        + " ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), contrasena=VALUES(contrasena), id_rol=VALUES(id_rol)",
                u.getId(), u.getNombre(), u.getUsuario(), u.getContrasena(), u.getIdRol());
    }

    public static void borrarUsuario(int id) {
        ejecutar("DELETE FROM usuarios WHERE id=?", id);
    }

    public static void guardarRuta(Ruta r) {
        ejecutar("INSERT INTO rutas (id, origen, destino, duracion, precio_base) VALUES (?,?,?,?,?)"
                        + " ON DUPLICATE KEY UPDATE origen=VALUES(origen), destino=VALUES(destino),"
                        + " duracion=VALUES(duracion), precio_base=VALUES(precio_base)",
                r.getIdRuta(), r.getOrigen(), r.getDestino(), r.getDuracion(), r.getPrecioBase());
    }

    public static void borrarRuta(int id) {
        ejecutar("DELETE FROM rutas WHERE id=?", id);
    }

    public static void guardarAutobus(Autobus a) {
        ejecutar("INSERT INTO autobuses (numero_economico, placas, capacidad) VALUES (?,?,?)"
                        + " ON DUPLICATE KEY UPDATE placas=VALUES(placas)",
                a.getNumeroEconomico(), a.getPlacas(), a.getCapacidad());
    }

    public static void borrarAutobus(String numeroEconomico) {
        ejecutar("DELETE FROM autobuses WHERE numero_economico=?", numeroEconomico);
    }

    public static void guardarCorrida(Corrida c) {
        ejecutar("INSERT INTO corridas (id, id_ruta, numero_autobus, fecha, hora, cancelada) VALUES (?,?,?,?,?,?)"
                        + " ON DUPLICATE KEY UPDATE cancelada=VALUES(cancelada)",
                c.getId(), c.getRuta().getIdRuta(), c.getAutobus().getNumeroEconomico(),
                Date.valueOf(c.getFecha()), Time.valueOf(c.getHora()), c.isCancelada());
    }

    public static void borrarCorrida(int id) {
        ejecutar("DELETE FROM lista_espera WHERE id_corrida=?", id);
        ejecutar("DELETE FROM boletos WHERE id_corrida=?", id); // solo quedan boletos cancelados
        ejecutar("DELETE FROM corridas WHERE id=?", id);
    }

    public static void guardarBoleto(Boleto b) {
        ejecutar("INSERT INTO boletos (folio, id_corrida, asiento, pasajero_nombre, pasajero_edad, pasajero_tipo,"
                        + " precio_pagado, estado, fecha_venta, vendedor, reembolso) VALUES (?,?,?,?,?,?,?,?,?,?,?)"
                        + " ON DUPLICATE KEY UPDATE id_corrida=VALUES(id_corrida), asiento=VALUES(asiento),"
                        + " estado=VALUES(estado), reembolso=VALUES(reembolso)",
                b.getFolio(), b.getCorrida().getId(), b.getAsiento(), b.getPasajero().getNombre(),
                b.getPasajero().getEdad(), b.getPasajero().getTipo().name(), b.getPrecioPagado(),
                b.getEstado().name(), Timestamp.valueOf(b.getFechaVenta()), b.getVendedor(), b.getReembolso());
    }

    public static void borrarBoleto(String folio) {
        ejecutar("DELETE FROM boletos WHERE folio=?", folio);
    }

    /** Refleja Cola.encolar(): agrega al pasajero al final de la fila de la corrida. */
    public static void encolarEspera(int idCorrida, Pasajero p) {
        ejecutar("INSERT INTO lista_espera (id_corrida, nombre, edad, tipo) VALUES (?,?,?,?)",
                idCorrida, p.getNombre(), p.getEdad(), p.getTipo().name());
    }

    /** Refleja Cola.desencolar(): borra al primero de la fila (el id mas chico) de la corrida. */
    public static void desencolarEspera(int idCorrida) {
        ejecutar("DELETE FROM lista_espera WHERE id_corrida=? ORDER BY id LIMIT 1", idCorrida);
    }
}
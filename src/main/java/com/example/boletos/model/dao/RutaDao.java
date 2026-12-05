package com.example.boletos.model.dao;

import com.example.boletos.DB.BaseDatos;
import com.example.boletos.DB.Persistencia;
import com.example.boletos.estructuras.Ordenamiento;
import com.example.boletos.model.models.Ruta;

import java.util.ArrayList;
import java.util.List;

public class RutaDao implements Dao<Ruta, Integer> {
    private final BaseDatos db = BaseDatos.getInstance();

    @Override
    public boolean create(Ruta ruta) {
        synchronized (BaseDatos.LOCK) {
            ruta.setIdRuta(db.siguienteIdRuta());
            db.rutas.agregar(ruta);
            Persistencia.guardarRuta(ruta);                           // NUEVO
            return true;
        }
    }

    @Override
    public List<Ruta> getAll() {
        synchronized (BaseDatos.LOCK) {
            return db.rutas.toList();
        }
    }

    @Override
    public Ruta getById(Integer id) {
        synchronized (BaseDatos.LOCK) {
            return db.rutas.buscar(r -> r.getIdRuta() == id);
        }
    }

    @Override
    public boolean update(Ruta nueva) {
        synchronized (BaseDatos.LOCK) {
            Ruta actual = getById(nueva.getIdRuta());
            if (actual == null) return false;
            actual.setOrigen(nueva.getOrigen());
            actual.setDestino(nueva.getDestino());
            actual.setDuracion(nueva.getDuracion());
            actual.setPrecioBase(nueva.getPrecioBase());
            Persistencia.guardarRuta(actual);                         // NUEVO
            return true;
        }
    }

    /** No se puede eliminar una ruta que tiene corridas programadas. */
    @Override
    public boolean delete(Integer id) {
        synchronized (BaseDatos.LOCK) {
            if (enUso(id)) return false;
            boolean ok = db.rutas.eliminar(r -> r.getIdRuta() == id); // CAMBIADO
            if (ok) Persistencia.borrarRuta(id);
            return ok;
        }
    }

    public boolean enUso(int idRuta) {
        synchronized (BaseDatos.LOCK) {
            return db.corridas.buscar(c -> c.getRuta().getIdRuta() == idRuta) != null;
        }
    }

    /**
     * CAMBIADO: ciudades (origen y destino) sin repetir y en orden alfabetico.
     * Se ordenan con MERGE SORT y luego se quitan las repetidas
     * (al estar ordenadas, las repetidas quedan juntas).
     */
    public List<String> getCiudades() {
        synchronized (BaseDatos.LOCK) {
            List<String> todas = new ArrayList<>();
            for (Ruta r : db.rutas) {
                todas.add(r.getOrigen());
                todas.add(r.getDestino());
            }
            Ordenamiento.mergeSort(todas, String::compareTo);
            List<String> ciudades = new ArrayList<>();
            for (String c : todas) {
                if (ciudades.isEmpty() || !ciudades.get(ciudades.size() - 1).equals(c)) {
                    ciudades.add(c);
                }
            }
            return ciudades;
        }
    }
}
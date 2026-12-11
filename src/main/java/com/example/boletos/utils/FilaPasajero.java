package com.example.boletos.utils;

import com.example.boletos.model.models.TipoPasajero;

/**
 * Datos de un pasajero en el formulario de compra.
 * El tipo ya viene elegido desde el inicio; si hay un error se guarda el mensaje
 * de cada campo para marcarlo en rojo y volver a mostrar lo que se escribio.
 */
public class FilaPasajero {
    private final int asiento;
    private final String nombre;
    private final String edad;
    private final TipoPasajero tipo;
    private final double precio;
    private String errorNombre;
    private String errorEdad;

    public FilaPasajero(int asiento, String nombre, String edad, TipoPasajero tipo, double precio) {
        this.asiento = asiento;
        this.nombre = nombre;
        this.edad = edad;
        this.tipo = tipo;
        this.precio = precio;
    }

    public int getAsiento() { return asiento; }
    public String getNombre() { return nombre; }
    public String getEdad() { return edad; }
    public TipoPasajero getTipo() { return tipo; }
    public double getPrecio() { return precio; }

    public String getErrorNombre() { return errorNombre; }
    public void setErrorNombre(String errorNombre) { this.errorNombre = errorNombre; }
    public String getErrorEdad() { return errorEdad; }
    public void setErrorEdad(String errorEdad) { this.errorEdad = errorEdad; }
    public boolean isConError() { return errorNombre != null || errorEdad != null; }
}

package com.example.boletos.estructuras;

import java.util.List;
import java.util.function.Function;

/**
 * BUSQUEDA BINARIA. Requisito: datos ORDENADOS por la llave.
 * Se compara con el de en medio y se descarta la mitad que no sirve. O(log n).
 * Necesita acceso por posicion, por eso no se aplica directo sobre la lista enlazada.
 */
public final class Busqueda {
    private Busqueda() {
    }

    public static <T, K extends Comparable<K>> T binaria(List<T> lista, K llave, Function<T, K> obtenerLlave) {
        int izquierda = 0;
        int derecha = lista.size() - 1;
        while (izquierda <= derecha) {
            int medio = (izquierda + derecha) / 2;
            T elemento = lista.get(medio);
            int comparacion = llave.compareTo(obtenerLlave.apply(elemento));
            if (comparacion == 0) {
                return elemento;
            } else if (comparacion < 0) {
                derecha = medio - 1;
            } else {
                izquierda = medio + 1;
            }
        }
        return null;
    }
}
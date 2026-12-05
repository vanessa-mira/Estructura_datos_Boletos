package com.example.boletos.estructuras;

import java.util.Comparator;
import java.util.List;

/**
 * MERGE SORT (divide y venceras, recursivo):
 *  1. Dividir el arreglo a la mitad. 2. Ordenar cada mitad. 3. Mezclar las dos mitades.
 * Caso base: 0 o 1 elementos ya esta ordenado. O(n log n). Es estable.
 */
public final class Ordenamiento {
    private Ordenamiento() {
    }

    /** Ordena la lista (la modifica) segun el criterio indicado. */
    public static <T> void mergeSort(List<T> lista, Comparator<T> criterio) {
        @SuppressWarnings("unchecked")
        T[] arreglo = (T[]) lista.toArray();
        mergeSort(arreglo, criterio);
        for (int i = 0; i < arreglo.length; i++) {
            lista.set(i, arreglo[i]);
        }
    }

    public static <T> void mergeSort(T[] arreglo, Comparator<T> criterio) {
        if (arreglo.length < 2) {
            return;
        }
        @SuppressWarnings("unchecked")
        T[] auxiliar = (T[]) new Object[arreglo.length];
        dividir(arreglo, auxiliar, 0, arreglo.length - 1, criterio);
    }

    private static <T> void dividir(T[] arreglo, T[] auxiliar, int inicio, int fin, Comparator<T> criterio) {
        if (inicio >= fin) {
            return; // caso base: 1 elemento
        }
        int medio = (inicio + fin) / 2;
        dividir(arreglo, auxiliar, inicio, medio, criterio);
        dividir(arreglo, auxiliar, medio + 1, fin, criterio);
        mezclar(arreglo, auxiliar, inicio, medio, fin, criterio);
    }

    private static <T> void mezclar(T[] arreglo, T[] auxiliar, int inicio, int medio, int fin, Comparator<T> criterio) {
        for (int k = inicio; k <= fin; k++) {
            auxiliar[k] = arreglo[k];
        }
        int i = inicio;      // recorre la mitad izquierda
        int j = medio + 1;   // recorre la mitad derecha
        int k = inicio;      // posicion donde se escribe
        while (i <= medio && j <= fin) {
            if (criterio.compare(auxiliar[i], auxiliar[j]) <= 0) {
                arreglo[k++] = auxiliar[i++];
            } else {
                arreglo[k++] = auxiliar[j++];
            }
        }
        while (i <= medio) {
            arreglo[k++] = auxiliar[i++];
        }
        while (j <= fin) {
            arreglo[k++] = auxiliar[j++];
        }
    }
}
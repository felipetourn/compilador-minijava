///[SinErrores]
// Interfaz generica implementada

interface Coleccion<T> {
    int tamanio();
}

class Lista<T> implements Coleccion<T> {
    int tamanio() {
        return 0;
    }
}

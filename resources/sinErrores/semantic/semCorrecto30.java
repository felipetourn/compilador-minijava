///[SinErrores]
// Interfaz generica que usa su parametro en retornos y parametros

interface Coleccion<T> {
    T primero();
    void agregar(T elemento);
    Coleccion<T> copiar(T[] elementos);
}

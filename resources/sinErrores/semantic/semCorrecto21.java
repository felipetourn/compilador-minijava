///[SinErrores]
// Miembros con tipos genericos, arreglos y referencias

class Caja<T> {
    T contenido;
    T[] varios;
    Caja<T> siguiente;
    Caja<Beta>[] cajas;

    Caja(T inicial) { }
    Caja<T> copiar(Caja<Caja<T>> otra, T[][] matriz) { return null; }
    static Beta crear() { return null; }
}

class Beta {
}

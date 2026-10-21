///[SinErrores]
// Genericos anidados validos

class Caja<T> {
}

class Lista<T> {
    Caja<Caja<T>> anidada;
    Caja<Lista<Alfa>>[] arreglo;

    Caja<Caja<Caja<T>>> profunda(Lista<Caja<T>> l) { return null; }
}

class Alfa {
}

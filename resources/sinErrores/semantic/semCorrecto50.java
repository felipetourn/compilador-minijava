///[SinErrores]
// Genericos anidados en todas las posiciones de una declaracion

class Caja<T> {
    T get() { return null; }
}

class Lista<T> {
}

class Beta {
}

interface Fuente<T> {
    Lista<T> dar();
}

class Deposito<T> {
    Caja<Lista<T>> actual;
    Caja<Lista<Caja<Beta>>> profundo;
    Caja<Lista<String>>[] varios;

    Deposito(Caja<Lista<T>> inicial) { }
    Caja<Lista<T>> copiar(Lista<Caja<Lista<T>>>[][] otros) { return null; }
    static Caja<Lista<Beta>> crear() { return null; }
}

interface Almacen<T> {
    Caja<Lista<T>> sacar(Fuente<Caja<T>> origen);
}

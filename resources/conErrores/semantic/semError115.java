///[Error:Base|23]
// Interfaz repetida en la lista de extends de una interfaz

class Caja<T> {
}

class Beta {
}

interface Fuente<T> {
    T dar();
}

interface Sumidero<T> {
    void tomar(T x);
}

interface Base {
    int valor();
}

interface Otra extends Base,
        Base {
}

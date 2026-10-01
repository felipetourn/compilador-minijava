///[Error:Kk|26]
// Metodo sin implementar de la segunda interfaz de la lista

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

interface Ii {
    int m();
}

class Kk implements Base, Ii {
    int valor() { }
}

///[Error:m|28]
// Metodo que no coincide con la segunda interfaz de la lista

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
    int m(int a);
}

class Kk implements Base, Ii {
    int valor() { }
    char m(int a) { }
}

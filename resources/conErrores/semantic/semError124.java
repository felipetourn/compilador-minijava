///[Error:T|22]
// Parametro de tipo no declarado en la lista de implements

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

class Kk implements Base, Fuente<T> {
}

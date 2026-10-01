///[Error:Aa|22]
// Ciclo de herencia a traves del segundo padre de una interfaz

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

interface Aa extends Bb, Cc {
}

interface Bb {
}

interface Cc extends Aa {
}

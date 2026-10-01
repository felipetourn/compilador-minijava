///[Error:Ll|33]
// Conflicto entre padres heredado a traves de un padre intermedio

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

interface Jj {
    char m();
}

interface Kk extends Ii {
}

interface Ll extends Kk, Jj {
}

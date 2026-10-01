///[Error:Kk|30]
// Conflicto entre los padres de una interfaz luego de instanciar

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

interface Ii<T> {
    T m();
}

interface Jj {
    String m();
}

interface Kk extends Ii<Beta>, Jj {
}

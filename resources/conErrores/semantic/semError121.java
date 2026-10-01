///[Error:Kk|30]
// Clase que implementa dos interfaces incompatibles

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

class Kk implements Ii, Jj {
    int m() { }
}

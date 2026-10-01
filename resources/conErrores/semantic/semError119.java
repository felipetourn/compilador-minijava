///[Error:m|31]
// Redeclaracion de un metodo que no coincide con el segundo padre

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

interface Kk extends Ii, Jj {
    int m();
}

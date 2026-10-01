///[Error:Kk|30]
// Dos padres de una interfaz con el mismo metodo y distinta firma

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
}

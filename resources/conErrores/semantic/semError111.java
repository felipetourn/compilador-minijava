///[Error:Beta|22]
// Clase en la lista de implements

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

class Todo implements Base, Beta {
}

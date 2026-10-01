///[Error:Fuente|23]
// Misma interfaz generica con distinto argumento en la lista de implements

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

class Tubo implements Fuente<String>,
        Fuente<Beta> {
}

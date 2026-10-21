///[SinErrores]
// Herencia multiple de interfaces: diamante, padres genericos instanciados, metodos de Object
// que satisfacen un contrato e interfaces que exigen el mismo metodo con la misma firma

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

interface Izq extends Base {
    int izq();
}

interface Der extends Base {
    int der();
}

interface Ambos extends Izq, Der {
}

class Todo implements Ambos {
    int valor() { return 0; }
    int izq() { return 0; }
    int der() { return 0; }
}

interface Canal<T> extends Fuente<T>, Sumidero<Caja<T>> {
}

class Tubo implements Canal<Beta>, Base {
    Beta dar() { return null; }
    void tomar(Caja<Beta> x) { }
    int valor() { return 0; }
}

interface Texto {
    String toString();
}

class Nombre implements Texto, Base {
    int valor() { return 0; }
}

interface Mismo {
    int valor();
}

class Doble implements Base, Mismo {
    int valor() { return 0; }
}

interface Generico<T> {
    T dar();
}

class Coincide implements Fuente<Beta>, Generico<Beta> {
    Beta dar() { return null; }
}

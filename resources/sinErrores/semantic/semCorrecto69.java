///[SinErrores]
// Herencia generica: el ancestro sin argumento conserva el nombre del parametro de tipo, el
// argumento se propaga por los niveles y los miembros heredados se instancian en cada uno

class Beta {
}

class Caja<T> {
    T obtener() { return null; }
    T[] obtenerTodos() { return null; }
    void guardar(T t) { }
}

class Anidado<T> extends Caja<Caja<T>> {
    Caja<T> obtener() { return null; }
    Caja<T>[] obtenerTodos() { return null; }
    void guardar(Caja<T> c) { }
}

class Concreto extends Anidado<Beta> {
    Caja<Beta> obtener() { return null; }
    Caja<Beta>[] obtenerTodos() { return null; }
    void guardar(Caja<Beta> c) { }
}

interface Lector<T> {
    T leer();
}

interface LectorDeCaja<T> extends Lector<Caja<T>> {
}

class LectorBeta implements LectorDeCaja<Beta> {
    Caja<Beta> leer() { return null; }
}

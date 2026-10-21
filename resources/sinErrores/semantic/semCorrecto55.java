///[SinErrores]
// Metodos genericos heredados de tipos genericos instanciados: el parametro del metodo
// oculta al de la clase y no se sustituye, y no se captura un parametro del metodo con el argumento

class Beta {
}

class Caja<T> {
}

class Envase<T> {
    <T> T ocultar(T x) { return null; }
    <U> U mixto(U x, T y) { return null; }
    <U> Caja<T> anidado(Caja<U> c) { return null; }
    <E> void captura(E x, T y) { }
}

class Concreto extends Envase<Beta> {
    <V> V ocultar(V x) { return null; }
    <W> W mixto(W x, Beta y) { return null; }
    <U> Caja<Beta> anidado(Caja<U> c) { return null; }
    <E> void captura(E x, Beta y) { }
}

class Generico<E> extends Envase<E> {
    <V> V ocultar(V x) { return null; }
    <W> W mixto(W x, E y) { return null; }
    <F> void captura(F x, E y) { }
}

class NietoGenerico extends Generico<Beta> {
    <G> void captura(G x, Beta y) { }
}

interface Proveedor<T> {
    <U> T dar(U u);
}

class ProveedorBeta implements Proveedor<Beta> {
    <X> Beta dar(X u) { return null; }
}

class ProveedorCaja<T> implements Proveedor<Caja<T>> {
    <U> Caja<T> dar(U u) { return null; }
}

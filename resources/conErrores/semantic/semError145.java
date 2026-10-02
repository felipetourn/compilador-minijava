///[Error:captura|9]
// La sustitucion no captura un parametro del metodo con el mismo nombre que el argumento

class Envase<T> {
    <E> void captura(E x, T y) { }
}

class Generico<E> extends Envase<E> {
    <F> void captura(F x, F y) { }
}

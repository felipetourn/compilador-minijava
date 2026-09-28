///[SinErrores]
// Herencia generica que pasa el parametro propio al ancestro

class Caja<T> {
}

class Beta<U> extends Caja<U> {
}

interface Iterable<T> {
}

class Coleccion<E> implements Iterable<E> {
}

interface Lista<E> extends Iterable<E> {
}

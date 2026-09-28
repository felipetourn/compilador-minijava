///[Error:U|7]
// Interfaz que extiende con un parametro de tipo distinto al propio

interface Iterable<T> {
}

interface Coleccion<T> extends Iterable<U> {
}

///[Error:W|19]
// Parametro de tipo no declarado anidado en un parametro arreglo

class Caja<T> {
    T get() { }
}

class Lista<T> {
}

class Beta {
}

interface Fuente<T> {
    Lista<T> dar();
}

class Deposito<T> {
    Caja<Lista<T>>[] m(Lista<Caja<T>>[][] p, Caja<Lista<W>>[] q) { }
}

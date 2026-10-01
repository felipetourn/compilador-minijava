///[Error:X|19]
// Parametro de tipo no declarado anidado en un parametro de constructor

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

class Deposito {
    Deposito(Caja<Lista<X>> p) { }
}

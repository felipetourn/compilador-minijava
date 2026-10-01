///[Error:U|19]
// Parametro de tipo ajeno anidado en el retorno de un metodo estatico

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
    static Caja<Lista<U>> crear() { }
}

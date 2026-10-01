///[Error:T|19]
// Parametro de tipo no declarado anidado en un atributo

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
    Caja<Lista<T>> x;
}

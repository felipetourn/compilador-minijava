///[Error:dar|19]
// Contrato que no coincide luego de instanciar con argumento anidado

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

class Productor implements Fuente<Caja<String>> {
    Lista<Caja<Object>> dar() { }
}

///[Error:dar|22]
// Contrato que no coincide a traves de una interfaz que extiende con argumento anidado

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

interface Canal<T> extends Fuente<Caja<T>> {
}

class Emisor implements Canal<String> {
    Lista<Caja<Beta>> dar() { }
}

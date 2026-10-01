///[Error:Productor|18]
// Metodo de interfaz instanciada con argumento anidado sin implementar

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

class Productor implements Fuente<Caja<Beta>> {
}

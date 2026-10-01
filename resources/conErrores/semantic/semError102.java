///[Error:Beta|18]
// Clase no generica con argumento anidada en el extends de una interfaz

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

interface Canal extends Fuente<Beta<Caja>> {
}

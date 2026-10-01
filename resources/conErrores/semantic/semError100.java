///[Error:Beta|19]
// Clase propia no generica con argumento, anidada en un parametro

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
    void guardar(Caja<Beta<String>> c) { }
}

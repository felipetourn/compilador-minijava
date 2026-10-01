///[Error:get|22]
// Redefinicion que no coincide a traves de una clase generica intermedia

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

class Envoltorio<T> extends Caja<Lista<T>> {
}

class Concreto extends Envoltorio<Beta> {
    Lista<String> get() { }
}

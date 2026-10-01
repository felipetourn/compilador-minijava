///[Error:get|19]
// Redefinicion que no coincide luego de instanciar con argumento anidado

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

class Envase extends Caja<Lista<String>> {
    Lista<Object> get() { }
}

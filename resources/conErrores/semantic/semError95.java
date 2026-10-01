///[Error:Object|19]
// Tipo predefinido no generico con argumento, anidado en un atributo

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
    Caja<Object<String>> x;
}

///[Error:Object|19]
// Tipo no generico con argumento en el cuarto nivel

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
    Caja<Lista<Caja<Lista<Object<Lista>>>>> x;
}

///[Error:obtener|12]
// Redefinicion con el parametro propio en lugar del tipo instanciado

class Caja<T> {
    T obtener() { }
}

class Alfa {
}

class Hijo<U> extends Caja<U> {
    Alfa obtener() { }
}

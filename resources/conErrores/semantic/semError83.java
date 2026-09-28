///[Error:obtener|15]
// Redefinicion con argumento generico anidado distinto

class Caja<T> {
    Lista<T> obtener() { }
}

class Lista<T> {
}

class Alfa {
}

class Hijo extends Caja<Alfa> {
    Lista<Hijo> obtener() { }
}

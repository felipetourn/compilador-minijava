///[Error:obtener|15]
// Redefinicion que no respeta la instanciacion del argumento generico

class Caja<T> {
    T obtener() { }
}

class Alfa {
}

class Beta {
}

class Hijo extends Caja<Alfa> {
    Beta obtener() { }
}

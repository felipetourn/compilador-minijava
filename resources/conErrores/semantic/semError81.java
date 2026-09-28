///[Error:obtener|12]
// Ancestro generico sin argumento conserva el parametro de tipo

class Caja<T> {
    T obtener() { }
}

class Alfa {
}

class Hijo extends Caja {
    Alfa obtener() { }
}

///[SinErrores]
// Cadena generica: el parametro se instancia en cada nivel

class Caja<T> {
    T obtener() { }
}

class Intermedia<U> extends Caja<U> {
    U obtener() { }
}

class Alfa {
}

class Hoja extends Intermedia<Alfa> {
    Alfa obtener() { }
}

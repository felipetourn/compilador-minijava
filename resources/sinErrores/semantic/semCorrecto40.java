///[SinErrores]
// Cadena generica: el parametro se instancia en cada nivel

class Caja<T> {
    T obtener() { return null; }
}

class Intermedia<U> extends Caja<U> {
    U obtener() { return null; }
}

class Alfa {
}

class Hoja extends Intermedia<Alfa> {
    Alfa obtener() { return null; }
}

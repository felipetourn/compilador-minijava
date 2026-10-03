///[Error:m|15]
// El tipo de retorno parametrizado del contrato tambien se exige

class Caja<T> {
}

class Entero {
}

interface Iota {
    Caja<String> m();
}

class Alfa implements Iota {
    Caja<Entero> m() { }
}

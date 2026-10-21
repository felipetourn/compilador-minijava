///[SinErrores]
// Redefinicion con el argumento generico instanciado

class Caja<T> {
    T obtener() { return null; }
    void cargar(T valor, T[] valores) { }
}

class Alfa {
}

class Hijo extends Caja<Alfa> {
    Alfa obtener() { return null; }
    void cargar(Alfa valor, Alfa[] valores) { }
}

///[SinErrores]
// Instanciacion en tipos anidados y arreglos

class Caja<T> {
    Lista<T>[] obtener(T[] valores) { }
}

class Lista<T> {
}

class Alfa {
}

class Hijo extends Caja<Alfa> {
    Lista<Alfa>[] obtener(Alfa[] otros) { }
}

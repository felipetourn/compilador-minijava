///[Error:Zeta|18]
// Clase no declarada anidada en el implements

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

class Productor implements Fuente<Lista<Zeta>> {
}

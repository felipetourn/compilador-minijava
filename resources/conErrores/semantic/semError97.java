///[Error:Zeta|18]
// Clase no declarada anidada en el extends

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

class Envase extends Caja<Lista<Zeta>> {
}

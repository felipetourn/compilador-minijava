///[Error:dar|15]
// Implementacion de una interfaz generica instanciada que no respeta la sustitucion

class Beta {
}

class Caja<T> {
}

interface Proveedor<T> {
    <U> T dar(U u);
}

class ProveedorCaja implements Proveedor<Caja<Beta>> {
    <U> Caja<U> dar(U u) { }
}

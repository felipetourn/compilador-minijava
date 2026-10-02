///[Error:m|15]
// El borrado descarta los argumentos de tipo: Caja<Beta> no coincide con el borrado Caja

class Beta {
}

class Caja<T> {
}

class Padre {
    <T> void m(Caja<T> c) { }
}

class Hijo extends Padre {
    void m(Caja<Beta> c) { }
}

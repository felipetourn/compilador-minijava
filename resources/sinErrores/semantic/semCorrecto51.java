///[SinErrores]
// Instanciacion de genericos anidados en herencia y contratos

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

interface Canal<T> extends Fuente<Caja<T>> {
}

class Envase extends Caja<Lista<String>> {
    Lista<String> get() { }
}

class Envoltorio<T> extends Caja<Lista<T>> {
    Lista<T> get() { }
}

class Concreto extends Envoltorio<Beta> {
    Lista<Beta> get() { }
}

class Productor implements Fuente<Caja<String>> {
    Lista<Caja<String>> dar() { }
}

class Emisor implements Canal<Beta> {
    Lista<Caja<Beta>> dar() { }
}

class Triple extends Caja<Caja<Caja<Beta>>> {
}

class Heredero extends Triple {
    Caja<Caja<Beta>> get() { }
}

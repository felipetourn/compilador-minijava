///[SinErrores]
// Instanciacion de genericos anidados en herencia y contratos

class Caja<T> {
    T get() { return null; }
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
    Lista<String> get() { return null; }
}

class Envoltorio<T> extends Caja<Lista<T>> {
    Lista<T> get() { return null; }
}

class Concreto extends Envoltorio<Beta> {
    Lista<Beta> get() { return null; }
}

class Productor implements Fuente<Caja<String>> {
    Lista<Caja<String>> dar() { return null; }
}

class Emisor implements Canal<Beta> {
    Lista<Caja<Beta>> dar() { return null; }
}

class Triple extends Caja<Caja<Caja<Beta>>> {
}

class Heredero extends Triple {
    Caja<Caja<Beta>> get() { return null; }
}

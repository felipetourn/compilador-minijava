///[SinErrores]
// Genericidad: argumento Object, tipo sin instanciar, parametro de tipo propio en subclases,
// metodos estaticos parametrizados y cadenas de instanciacion

class Entero {
}

class Caja<T> {
    T contenido;
    Caja() { }
    Caja(T inicial) { }
    static <U> Caja<U> de(U u) { return null; }
}

class Lista<T> {
}

class Bodega extends Caja<Caja<Lista<String>>> {
    Bodega(Caja<Lista<String>> inicial) { }
}

class Crudo extends Caja {
    static <U> U crear(U u) { return null; }
}

class Concreto extends Caja<Entero> {
    Entero interno;
    static Entero vacio() { return null; }
}

interface Fuente<T> {
    T obtener();
}

interface Anidada<T> extends Fuente<Caja<T>> {
}

class Emisor implements Anidada<Entero> {
    Caja<Entero> obtener() { return null; }
}

class Parametrizada<E> {
    E valor;
    static <U> U identico(U u) { return null; }
    <U> U combinar(U u, E e) { return null; }
    static <U> U[] copiar(U[] datos) { return null; }
}

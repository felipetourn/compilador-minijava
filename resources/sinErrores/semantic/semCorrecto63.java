///[SinErrores]
// Genericidad: argumento Object, tipo sin instanciar, parametro de tipo propio en subclases,
// metodos estaticos parametrizados y cadenas de instanciacion

class Entero {
}

class Caja<T> {
    T contenido;
    Caja() { }
    Caja(T inicial) { }
    static <U> Caja<U> de(U u) { }
}

class Lista<T> {
}

class Bodega extends Caja<Caja<Lista<String>>> {
    Bodega(Caja<Lista<String>> inicial) { }
}

class Crudo extends Caja {
    static <U> U crear(U u) { }
}

class Concreto extends Caja<Entero> {
    Entero interno;
    static Entero vacio() { }
}

interface Fuente<T> {
    T obtener();
}

interface Anidada<T> extends Fuente<Caja<T>> {
}

class Emisor implements Anidada<Entero> {
    Caja<Entero> obtener() { }
}

class Parametrizada<E> {
    E valor;
    static <U> U identico(U u) { }
    <U> U combinar(U u, E e) { }
    static <U> U[] copiar(U[] datos) { }
}

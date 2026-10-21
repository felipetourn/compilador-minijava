///[SinErrores]
// Programa que recorre la tabla de simbolos completa: tipos, genericos, herencia multiple de
// interfaces, sellado, final, sobrecarga por aridad, redefinicion, atributos y constructores

class Entero {
}

class Caja<T> {
    T contenido;

    Caja(T inicial) { }

    static <U> Caja<U> de(U u) { return null; }
}

interface Lector<T> {
    T leer();
    void leer(int veces);
}

interface Escritor<T> {
    void escribir(T t);
}

interface Doble<T> extends Lector<T>, Escritor<Caja<T>> {
}

final class Libro implements Doble<String> {
    String leer() { return null; }
    void leer(int veces) { }
    void escribir(Caja<String> c) { }
}

class Revista extends Caja<Caja<Entero>> {
    Revista(Caja<Entero> inicial) { }
    int cantidad;
}

sealed class Nodo permits HojaNodo, RamaNodo {
}

final class HojaNodo extends Nodo {
    int etiqueta;
}

non-sealed class RamaNodo extends Nodo {
    Nodo siguiente;
}

class SubRama extends RamaNodo {
}

interface Escribible {
    void escribir();
}

final class Terminal implements Escribible {
    private int veces;

    private Terminal() { }

    public Terminal(int veces) { }

    void escribir() { }
    void escribir(int n) { }
    String toString() { return null; }
}

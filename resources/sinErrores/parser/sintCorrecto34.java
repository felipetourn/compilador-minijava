///[SinErrores]
// Genericidad: declaracion, anidamiento, diamante

interface Coleccionable<T> extends Iterable<T> {
    T primero();
    Lista<T> todos();
    Caja<Lista<T>> agrupados();
    void agregar(T elemento);
    void fusionar(Lista<Caja<T>> otras);
}

interface Simple {
    int valor();
}

class Caja<T> implements Coleccionable<T> {

    T contenido;
    T[] arreglo;
    Lista<T> lista;
    Lista<Persona> concretos;
    Caja<Lista<T>> anidada;
    Caja<Lista<Caja<Persona>>> profunda;
    Lista<T>[] arregloGenerico;

    public Caja() { }
    public Caja(T inicial) { }
    private Caja(Lista<Caja<T>> otras, int cantidad) { }

    T primero() { }
    Lista<T> todos() { }
    Caja<Lista<T>> agrupados() { }
    void agregar(T elemento) { }
    void fusionar(Lista<Caja<T>> otras) { }

    static Lista<Caja<Persona>> estatico(Caja<Lista<Persona>> a, Persona b, Lista<Persona> c) { }

    static void instanciacion() {
        var a = new Caja<>();
        var b = new Caja<Persona>();
        var c = new Caja<T>();
        var d = new Caja<Lista<T>>();
        var e = new Caja<Lista<Caja<Persona>>>();
        var f = new Lista<>(1, 2);
        var g = new Caja<>().usar();
        Caja<Persona> h = new Caja<>();
        Lista<Caja<T>> i = new Lista<Caja<T>>();
    }

    static void declaraciones() {
        Caja<Persona> a;
        Caja<Persona> b = null;
        Caja<Lista<T>> c, d, e = null;
        Lista<Caja<Lista<Persona>>> f;
        T g;
        T[] h;
        Caja<T>[] i;
    }
}

class Base<T> extends Raiz {
}

class Raiz implements Simple {
    int valor() { }
}

class SinGenericidad extends Caja<Persona> {
    int valor() { }
}

interface Iterable<T> {
}

class Lista<T> {
}

class Persona {
}

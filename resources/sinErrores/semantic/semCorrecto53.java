///[SinErrores]
// Metodos genericos: declaracion en clases e interfaces, varios parametros de tipo,
// static, visibilidad, arreglos, tipos anidados y parametro de la clase oculto por el del metodo

class Caja<T> {
    T valor;
}

class Beta {
}

class Util {
    <T> T identidad(T x) { return null; }
    static <T> T primero(T[] xs) { return null; }
    public static <A, B> A izquierda(A a, B b) { return null; }
    private <T> Caja<T> envolver(T x) { return null; }
    public <T> void local(T x) {
        T y = x;
        T[] ys = new T[3];
        Caja<T> c = null;
    }
    <K, V> Caja<V> par(Caja<K> k, V[][] v) { return null; }
    <U> Caja<Caja<U>> anidar(Caja<Caja<U>> c) { return null; }
    <T> void sinUso() { }
    void normal(Beta b) { }
}

class Contenedor<T> {
    T dato;
    Contenedor(T inicial) { }
    <U> U convertir(T t, U u) { return null; }
    <T> T ocultar(T x) { return null; }
    <U> Caja<U> mezclar(Caja<T> c, U u) { return null; }
    static <U> U estatico(U u) { return null; }
}

interface Fabrica<T> {
    <U> U crear(T t, U u);
    <A, B> void doble(A a, B b);
    <T> T ocultar(T x);
    T base();
}

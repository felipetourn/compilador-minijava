///[SinErrores]
// Metodos estaticos en clases genericas: pueden declarar sus propios parametros de tipo, aunque
// tengan el mismo nombre que el de la clase, y los de instancia siguen usando el de la clase

class Caja<T> {
    T contenido;
    static int contar(int n) { return 0; }
    static <T> T identidad(T x) { return null; }
    static <U> Caja<U> crear(U valor) { return null; }
    static final <U> U[] copiar(U[] datos) { return null; }
    T obtener() { return null; }
    <U> T combinar(U otro, Caja<T> caja) { return null; }
}

class Pila<E> extends Caja<E> {
    static <E> E tope(Pila<E> pila) { return null; }
}

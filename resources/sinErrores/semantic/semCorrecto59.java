///[SinErrores]
// Metodos estaticos en clases genericas: pueden declarar sus propios parametros de tipo, aunque
// tengan el mismo nombre que el de la clase, y los de instancia siguen usando el de la clase

class Caja<T> {
    T contenido;
    static int contar(int n) { }
    static <T> T identidad(T x) { }
    static <U> Caja<U> crear(U valor) { }
    static final <U> U[] copiar(U[] datos) { }
    T obtener() { }
    <U> T combinar(U otro, Caja<T> caja) { }
}

class Pila<E> extends Caja<E> {
    static <E> E tope(Pila<E> pila) { }
}

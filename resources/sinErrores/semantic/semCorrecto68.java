///[SinErrores]
// Metodos genericos: declaracion en cualquier posicion de la clase, ocultamiento del parametro de
// la clase, uso del parametro de la clase junto al del metodo y reimplementacion del contrato

class Beta {
}

class Caja<T> {
    T valor;
}

class Util {
    <T> T primero(T[] datos) { }
    static <T> T segundo(T[] datos) { }
    private final <T> T tercero(T[] datos) { }
    final static <T> T[] cuarto(T[] datos) { }
    public <A, B> B quinto(A a, B b) { }
}

class Contexto<T> {
    T propio;
    <U> U mezcla(U u, T t) { }
    <T> T oculta(T t) { }
    static <U> U estatico(U u) { }
    static <T> T[] arreglo(T[] t) { }
}

interface Fuente<T> {
    <U> U elegir(T t, U[] candidatos);
}

class Implementadora implements Fuente<Beta> {
    <V> V elegir(Beta t, V[] candidatos) { }
}

class ContextoBeta extends Contexto<Beta> {
    <U> U mezcla(U u, Beta t) { }
    <V> V oculta(V t) { }
}

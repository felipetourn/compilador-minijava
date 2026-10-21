///[SinErrores]
// Metodos genericos: declaracion en cualquier posicion de la clase, ocultamiento del parametro de
// la clase, uso del parametro de la clase junto al del metodo y reimplementacion del contrato

class Beta {
}

class Caja<T> {
    T valor;
}

class Util {
    <T> T primero(T[] datos) { return null; }
    static <T> T segundo(T[] datos) { return null; }
    private final <T> T tercero(T[] datos) { return null; }
    final static <T> T[] cuarto(T[] datos) { return null; }
    public <A, B> B quinto(A a, B b) { return null; }
}

class Contexto<T> {
    T propio;
    <U> U mezcla(U u, T t) { return null; }
    <T> T oculta(T t) { return null; }
    static <U> U estatico(U u) { return null; }
    static <T> T[] arreglo(T[] t) { return null; }
}

interface Fuente<T> {
    <U> U elegir(T t, U[] candidatos);
}

class Implementadora implements Fuente<Beta> {
    <V> V elegir(Beta t, V[] candidatos) { return null; }
}

class ContextoBeta extends Contexto<Beta> {
    <U> U mezcla(U u, Beta t) { return null; }
    <V> V oculta(V t) { return null; }
}

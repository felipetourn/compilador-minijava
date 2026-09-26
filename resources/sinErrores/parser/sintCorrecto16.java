///[SinErrores]
class Base {
}

interface Ordenable {
}

interface Comparable<T> extends Ordenable {
    int compareTo(T other);
    void reset();
}

class Persona<T> extends Base {
    public int edad;
    private String nombre;
    boolean[] flags;
    Persona<T> siguiente;
    T generico;

    public Persona() {
    }

    private Persona(int x, String s) {
    }

    static Persona crear() {
        return new Persona();
    }
}
///[Error:m|9]
// Un metodo generico de una clase no implementa un metodo de interfaz no generico

interface Iota {
    void m(Object o);
}

class Alfa implements Iota {
    <T> void m(T o) { }
}

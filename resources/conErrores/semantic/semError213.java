///[Error:T|9]
// El parametro de tipo de la interfaz no es visible en la clase que la implementa

interface Iota<T> {
    void m(T t);
}

class Alfa implements Iota<String> {
    void m(T t) { }
}

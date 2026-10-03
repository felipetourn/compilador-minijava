///[Error:m|9]
// El contrato de una interfaz generica tambien se instancia dentro de un arreglo

interface Iota<T> {
    void m(T[] t);
}

class Alfa implements Iota<String> {
    void m(Object[] t) { }
}

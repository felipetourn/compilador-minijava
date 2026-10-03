///[Error:m|9]
// El metodo propio puede ser generico, pero no puede sustituir al parametro de la clase

interface Iota {
    void m(String s);
}

class Alfa implements Iota {
    <T> void m(T s) { }
}

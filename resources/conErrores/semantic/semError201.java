///[Error:Alfa|8]
// Sobrecargar no alcanza: ningun metodo propio tiene la aridad que pide el contrato

interface Iota {
    void m(int n);
}

class Alfa implements Iota {
    void m() { }
    void m(int n, int k) { }
}

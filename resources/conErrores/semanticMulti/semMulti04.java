///[Error:a|5][Error:T|6][Error:m|11]
// Un parametro formal o de tipo repetido invalida al metodo, que no entra en la tabla de simbolos

class Alfa {
    void m(int a, int a) { }
    <T, T> void n(T x) { }
    void m(int b, int c) { }
}

class Beta extends Alfa {
    void m(char b, char c) { }
    int n(int x) { }
}

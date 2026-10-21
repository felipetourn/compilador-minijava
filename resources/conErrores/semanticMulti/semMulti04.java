///[Error:a|7][Error:T|8][Error:m|9]
// Un parametro formal o de tipo repetido invalida al metodo, que no entra en la tabla de
// simbolos. Al quedar registrada su clave, el siguiente metodo con la misma aridad se reporta
// como declaracion repetida, y la clase queda sin ningun m de dos parametros

class Alfa {
    void m(int a, int a) { }
    <T, T> void n(T x) { }
    void m(int b, int c) { }
}

class Beta extends Alfa {
    void m(char b, char c) { }
    int n(int x) { return 0; }
}

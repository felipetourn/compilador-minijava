///[SinErrores]
// Mismos nombres de parametros en distintos metodos y constructores

class Alfa {
    int a;

    Alfa(int a, int b) { }
    void m(int a, int b) { }
    void n(char a, char b) { }
}

///[SinErrores]
// Sobrecarga de metodos por cantidad de parametros

class Alfa {
    void m() { }
    int m(int a) { return 0; }
    boolean m(int a, char b) { return false; }
    static void m(int a, char b, boolean c) { }
}

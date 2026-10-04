///[Error:a|6][Error:m|7]
// Un metodo rechazado por un error propio igual ocupa su clave: el siguiente metodo con el
// mismo nombre y aridad es una declaracion repetida, aunque difieran los parametros

class Alfa {
    void m(int a, int a) { }
    void m(int b, int c) { }
}

///[SinErrores]
// Sobrecarga en el hijo de un metodo heredado

class Padre {
    void mostrar() { }
}

class Hijo extends Padre {
    void mostrar(int veces) { }
    static void mostrar(int a, int b) { }
}

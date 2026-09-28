///[Error:cargar|9]
// Redefinicion con los parametros en otro orden

class Padre {
    void cargar(int a, char b) { }
}

class Hijo extends Padre {
    void cargar(char b, int a) { }
}

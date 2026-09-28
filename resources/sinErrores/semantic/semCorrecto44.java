///[SinErrores]
// Redefinicion correcta de un metodo del abuelo en una cadena declarada en desorden

class Hijo extends Padre {
    void mostrar() { }
    int y;
}

class Padre extends Abuelo {
    int x;
}

class Abuelo {
    void mostrar() { }
}

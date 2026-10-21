///[SinErrores]
// Redefinicion con la misma signatura y otros nombres de parametros

class Padre {
    int calcular(int a, char b) { return 0; }
}

class Hijo extends Padre {
    int calcular(int x, char y) { return 0; }
}

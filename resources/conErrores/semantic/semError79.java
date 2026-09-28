///[Error:mostrar|12]
// Redefinicion incorrecta de un metodo del abuelo

class Abuelo {
    void mostrar() { }
}

class Padre extends Abuelo {
}

class Hijo extends Padre {
    int mostrar() { }
}

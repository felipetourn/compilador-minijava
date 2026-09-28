///[Error:mostrar|9]
// Estatico con la clave de un metodo de instancia heredado

class Padre {
    void mostrar() { }
}

class Hijo extends Padre {
    static void mostrar() { }
}

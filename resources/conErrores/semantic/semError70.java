///[Error:crear|9]
// Metodo de instancia con la clave de un estatico heredado

class Padre {
    static void crear() { }
}

class Hijo extends Padre {
    void crear() { }
}

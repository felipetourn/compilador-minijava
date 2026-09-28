///[Error:contar|9]
// Estatico con la clave de un estatico heredado

class Padre {
    static int contar() { }
}

class Hijo extends Padre {
    static int contar() { }
}

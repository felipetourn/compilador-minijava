///[SinErrores]
// Interfaz que extiende otra, implementada y heredada

interface Base {
    void iniciar();
}

interface Contrato extends Base {
    void procesar();
}

class Alfa implements Contrato {
    void iniciar() { }
    void procesar() { }
}

class Beta extends Alfa {
    void procesar() { }
}

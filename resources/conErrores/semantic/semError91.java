///[Error:Alfa|12]
// Falta un metodo heredado de la interfaz padre

interface Base {
    void iniciar();
}

interface Contrato extends Base {
    void procesar();
}

class Alfa implements Contrato {
    void procesar() { }
}

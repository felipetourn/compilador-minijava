///[Error:procesar|9]
// Un metodo estatico no implementa un metodo de interfaz

interface Contrato {
    void procesar();
}

class Alfa implements Contrato {
    static void procesar() { }
}

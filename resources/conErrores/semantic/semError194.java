///[Error:Alfa|10]
// Alcanza con implementar algunos metodos: falta uno solo y el contrato no se cumple

interface Iota {
    void iniciar();
    void detener();
    int estado();
}

class Alfa implements Iota {
    void iniciar() { }
    void detener() { }
}

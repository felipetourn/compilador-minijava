///[Error:cargar|9]
// Implementacion con tipo de parametro distinto

interface Contrato {
    void cargar(int valor);
}

class Alfa implements Contrato {
    void cargar(char valor) { }
}

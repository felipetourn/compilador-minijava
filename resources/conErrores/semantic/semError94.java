///[Error:cargar|9]
// Parametro generico sin instanciar no coincide con un tipo concreto

interface Contrato<T> {
    void cargar(T valor);
}

class Alfa implements Contrato {
    void cargar(String valor) { }
}

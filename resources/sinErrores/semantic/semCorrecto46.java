///[SinErrores]
// Implementacion con el argumento generico instanciado

interface Contrato<T> {
    T obtener();
    void cargar(T valor);
}

class Alfa implements Contrato<String> {
    String obtener() { }
    void cargar(String valor) { }
}

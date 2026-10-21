///[SinErrores]
// Implementacion con el argumento generico instanciado

interface Contrato<T> {
    T obtener();
    void cargar(T valor);
}

class Alfa implements Contrato<String> {
    String obtener() { return null; }
    void cargar(String valor) { }
}

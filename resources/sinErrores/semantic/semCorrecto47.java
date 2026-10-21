///[SinErrores]
// Implementacion conservando el parametro de tipo

interface Contrato<T> {
    T obtener();
}

class Alfa<T> implements Contrato<T> {
    T obtener() { return null; }
}

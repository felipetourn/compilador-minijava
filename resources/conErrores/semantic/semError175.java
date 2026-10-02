///[Error:T|6]
// Un metodo final y estatico tampoco puede usar el parametro de tipo de la clase, ni en un arreglo

class Caja<T> {
    T contenido;
    static final int contar(int n, T[] datos) { }
}

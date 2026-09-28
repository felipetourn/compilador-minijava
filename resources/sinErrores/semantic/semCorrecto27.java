///[SinErrores]
// Parametro de tipo en todos los miembros de una clase generica

class Caja<T> {
    T contenido;
    T[] varios;
    T[][] matriz;

    Caja(T inicial, T[] resto) { }
    T obtener() { }
    void cargar(T valor, T[] valores) { }
    static T[] crear(int n) { }
}

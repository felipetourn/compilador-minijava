///[Error:int|6]
// El argumento de una instanciacion debe ser un idGen o un idClase

class Alfa<T> {
    void m() {
        var x = new Alfa<int>();
    }
}

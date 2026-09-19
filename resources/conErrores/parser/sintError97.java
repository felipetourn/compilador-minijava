///[Error:this|5]
// this en la rama falsa de un ternario en el cuerpo
class Clase1 {
    void m() {
        var f = x -> c ? 1 : this;
    }
}
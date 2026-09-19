///[Error:this|5]
// this como segundo argumento en el cuerpo
class Clase1 {
    void m() {
        var f = x -> m(1, this);
    }
}
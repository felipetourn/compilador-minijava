///[Error:this|5]
// this como unico argumento en el cuerpo
class Clase1 {
    void m() {
        var f = x -> m(this);
    }
}
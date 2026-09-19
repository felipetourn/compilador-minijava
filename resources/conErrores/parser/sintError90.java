///[Error:this|5]
// this como cuerpo de una lambda sin parentesis
class Clase1 {
    void m() {
        var f = x -> this;
    }
}
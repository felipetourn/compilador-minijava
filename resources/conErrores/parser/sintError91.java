///[Error:this|5]
// this como cuerpo de una lambda sin parametros
class Clase1 {
    void m() {
        var f = () -> this;
    }
}
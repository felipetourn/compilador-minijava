///[Error:this|5]
// this como cuerpo de una lambda con un parametro entre parentesis
class Clase1 {
    void m() {
        var f = (x) -> this.campo;
    }
}
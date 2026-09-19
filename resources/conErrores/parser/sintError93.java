///[Error:this|5]
// this despues de un operador unario en el cuerpo
class Clase1 {
    void m() {
        var f = x -> !this;
    }
}
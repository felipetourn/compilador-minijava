///[Error:this|5]
// this despues de un operador binario en el cuerpo
class Clase1 {
    void m() {
        var f = x -> a + this;
    }
}
///[Error:this|5]
// this en una lambda anidada sin parentesis
class Clase1 {
    void m() {
        var f = x -> y -> this;
    }
}
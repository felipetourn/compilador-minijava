///[Error:this|5]
// this en una lambda anidada sin parametros
class Clase1 {
    void m() {
        var f = x -> () -> this;
    }
}
///[Error:this|5]
// this en una lambda anidada entre parentesis
class Clase1 {
    void m() {
        var f = x -> (y -> this);
    }
}
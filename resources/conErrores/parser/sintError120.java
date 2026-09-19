///[Error:this|5]
// this en una lambda anidada con varios parametros
class Clase1 {
    void m() {
        var f = x -> (y, z) -> this;
    }
}
///[Error:1|5]
// Parametro no identificador en una lambda anidada
class Clase1 {
    void m() {
        var f = x -> (y, 1) -> y;
    }
}
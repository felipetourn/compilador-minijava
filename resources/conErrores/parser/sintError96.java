///[Error:this|5]
// this en la rama verdadera de un ternario en el cuerpo
class Clase1 {
    void m() {
        var f = x -> c ? this : 1;
    }
}
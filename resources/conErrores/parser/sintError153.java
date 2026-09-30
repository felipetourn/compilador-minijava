///[Error:=|5]
// Asignacion multiple dentro del cuerpo de una lambda
class Clase1 {
    void m() {
        var d = x -> y = z = 1;
    }
}
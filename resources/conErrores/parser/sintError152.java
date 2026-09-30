///[Error:=|5]
// Asignacion multiple con lambda a la derecha
class Clase1 {
    void m() {
        this.a = this.b = x -> x;
    }
}
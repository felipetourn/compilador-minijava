///[Error:this|5]
// this a la derecha de una asignacion en el cuerpo
class Clase1 {
    void m() {
        var f = x -> a = this;
    }
}
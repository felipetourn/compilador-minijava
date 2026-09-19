///[Error:this|5]
// this dentro de un parentesis que no empieza con idMetVar en el cuerpo
class Clase1 {
    void m() {
        var f = x -> (1 + this);
    }
}
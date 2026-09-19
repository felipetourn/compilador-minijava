///[Error:this|5]
// this dentro de un parentesis que empieza con idMetVar en el cuerpo
class Clase1 {
    void m() {
        var f = x -> (a + this);
    }
}
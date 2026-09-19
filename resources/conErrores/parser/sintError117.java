///[Error:this|5]
// this en el acceso que sigue a un parentesis en el cuerpo
class Clase1 {
    void m() {
        var f = x -> (a).m(this);
    }
}
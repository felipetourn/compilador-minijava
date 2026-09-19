///[Error:this|5]
// this como argumento de un metodo encadenado en el cuerpo
class Clase1 {
    void m() {
        var f = x -> a.b.m(this);
    }
}
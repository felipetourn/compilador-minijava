///[Error:this|5]
// this como argumento de una llamada estatica en el cuerpo
class Clase1 {
    void m() {
        var f = x -> Fabrica.crear(this);
    }
}
///[Error:this|5]
// this como argumento de un constructor generico en el cuerpo
class Clase1 {
    void m() {
        var f = x -> new Lista<Persona>(this);
    }
}
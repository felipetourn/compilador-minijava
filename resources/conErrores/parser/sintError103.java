///[Error:this|5]
// this como argumento de un constructor en el cuerpo
class Clase1 {
    void m() {
        var f = x -> new Persona(this);
    }
}
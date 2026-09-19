///[Error:this|5]
// this como dimension de un arreglo de clase generica en el cuerpo
class Clase1 {
    void m() {
        var f = x -> new Lista<Persona>[this];
    }
}
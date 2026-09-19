///[Error:this|5]
// this como dimension de un arreglo primitivo en el cuerpo
class Clase1 {
    void m() {
        var f = x -> new int[this];
    }
}
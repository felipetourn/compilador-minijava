///[Error:this|5]
// this como segunda dimension de un arreglo en el cuerpo
class Clase1 {
    void m() {
        var f = x -> new int[1][this];
    }
}
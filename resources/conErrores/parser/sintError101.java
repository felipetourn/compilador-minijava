///[Error:this|5]
// this como indice de un acceso a arreglo en el cuerpo
class Clase1 {
    void m() {
        var f = x -> a[this];
    }
}
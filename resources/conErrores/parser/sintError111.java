///[Error:this|5]
// this en un inicializador de arreglo en el cuerpo
class Clase1 {
    void m() {
        var f = x -> new int[]{this};
    }
}
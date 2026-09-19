///[Error:this|5]
// this en un inicializador anidado despues de una coma en el cuerpo
class Clase1 {
    void m() {
        var f = x -> new int[][]{{1}, {this}};
    }
}
///[Error:this|5]
// this en una lambda que es cuerpo de un ternario externo
class Clase1 {
    void m() {
        var f = c ? x -> this : null;
    }
}
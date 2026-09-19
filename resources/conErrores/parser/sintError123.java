///[Error:this|5]
// this en una lambda que es argumento de un metodo
class Clase1 {
    void m() {
        m(x -> this);
    }
}
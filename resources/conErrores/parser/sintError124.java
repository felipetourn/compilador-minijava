///[Error:this|5]
// this en una lambda retornada
class Clase1 {
    void m() {
        return x -> this;
    }
}
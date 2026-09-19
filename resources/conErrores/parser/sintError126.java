///[Error:this|5]
// this en el cuerpo aunque haya un this fuera de la lambda
class Clase1 {
    void m() {
        this.m(x -> this);
    }
}
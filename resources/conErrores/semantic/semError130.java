///[Error:V|5]
// Tipo generico no declarado en el retorno de un metodo generico de una clase generica

class Envase<T> {
    <U> V m(U x, T y) { }
}

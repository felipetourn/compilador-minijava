///[Error:Figura|7]
// Interfaz que extiende una interfaz no generica con argumento

interface Figura {
}

interface Poligono extends Figura<Poligono> {
}

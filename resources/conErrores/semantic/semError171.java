///[Error:Circulo|4]
// Un tipo repetido en el permits

sealed class Figura permits Circulo, Circulo {
}

final class Circulo extends Figura {
}

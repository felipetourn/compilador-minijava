///[Error:Circulo|4]
// Un tipo del permits que hereda indirectamente no cuenta

sealed class Figura permits Cuadrado, Circulo {
}

non-sealed class Cuadrado extends Figura {
}

final class Circulo extends Cuadrado {
}

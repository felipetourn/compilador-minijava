///[Error:Circulo|4]
// Un tipo del permits debe heredar directamente del tipo sellado

sealed class Figura permits Circulo {
}

final class Circulo {
}

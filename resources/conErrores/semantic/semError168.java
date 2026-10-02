///[Error:Omega|4]
// Un tipo del permits debe estar declarado

sealed class Figura permits Circulo, Omega {
}

final class Circulo extends Figura {
}

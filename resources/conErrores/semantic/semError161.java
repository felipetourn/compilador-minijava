///[Error:Figura|10]
// Una clase que no esta en el permits no puede extender a la clase sellada

sealed class Figura permits Circulo {
}

final class Circulo extends Figura {
}

final class Cuadrado extends Figura {
}

///[SinErrores]
// Sellado: los subtipos directos completan el permits, una interfaz sellada admite clases y otras
// interfaces, y un non-sealed abre el subarbol que cuelga de el

sealed class Figura permits Circulo, Cuadrado {
}

final class Circulo extends Figura {
}

non-sealed class Cuadrado extends Figura {
}

class Rombo extends Cuadrado {
}

sealed interface Forma permits Dibujable, Ocultable {
}

sealed interface Dibujable extends Forma permits Trazo {
}

final class Trazo implements Dibujable {
}

non-sealed interface Ocultable extends Forma {
}

interface Auxiliar extends Ocultable {
}

final class Nieta extends Rombo {
}

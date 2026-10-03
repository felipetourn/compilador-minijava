///[Error:Circulo|8][Error:Figura|11][Error:SinModificador|17][Error:Colgado|20]
// Errores de sellado en varias declaraciones: cada encabezado se controla por separado y el
// analisis sigue con la declaracion siguiente

sealed class Figura permits Circulo {
}

class Circulo extends Figura {
}

final class Cuadrado extends Figura {
}

sealed interface Sello {
}

class SinModificador implements Sello {
}

non-sealed class Colgado {
}

final class Nieta extends Colgado {
}

///[Error:Forma|10]
// Una clase que no esta en el permits no puede implementar a la interfaz sellada

sealed interface Forma permits Punto {
}

final class Punto implements Forma {
}

final class Linea implements Forma {
}

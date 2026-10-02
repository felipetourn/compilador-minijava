///[Error:Punto|7]
// Una clase que implementa una interfaz sellada debe ser final, sealed o non-sealed

sealed interface Forma permits Punto {
}

class Punto implements Forma {
}

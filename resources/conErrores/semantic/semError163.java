///[Error:Circulo|7]
// El subtipo directo de una clase sellada debe ser final, sealed o non-sealed

sealed class Figura permits Circulo {
}

class Circulo extends Figura {
}

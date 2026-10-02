///[Error:Hoja|9][Error:Figura|26][Error:Suelta|29][Error:m|17]
// Errores de final y sealed en varias declaraciones: los de encabezado se reportan en el control de
// declaraciones y la redefinicion de un metodo final en la consolidacion

final class Hoja {
    final void m() { }
}

class Rama extends Hoja {
}

class Base {
    final void m() { }
}

class Derivada extends Base {
    void m() { }
}

sealed class Figura permits Circulo {
}

final class Circulo extends Figura {
}

class Cuadrado extends Figura {
}

non-sealed class Suelta {
}

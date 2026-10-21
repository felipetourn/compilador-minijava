///[SinErrores]
// Atributos y metodos con el mismo nombre en padre e hijo sin conflicto

class Padre {
    int valor;
}

class Hijo extends Padre {
    int valor() { return 0; }
}

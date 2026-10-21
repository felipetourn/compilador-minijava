///[SinErrores]
// Tipos declarados despues de usarse en atributos, metodos y constructores

class Alfa {
    Beta b;
    Gama[] gamas;

    Alfa(Beta b) { }
    Gama obtener(Beta[] bs) { return null; }
}

class Beta {
}

interface Gama {
}

///[SinErrores]
// Clase e interfaz con miembros, herencia valida

interface Figura {
    int area();
}

class Cuadrado implements Figura {
    int lado;

    int area() {
        return lado * lado;
    }
}

class CuadradoGrande extends Cuadrado {
    boolean grande;
}

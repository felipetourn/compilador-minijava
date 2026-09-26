///[SinErrores]
// Interfaz con metodos sobrecargados y clase que la implementa

interface Figura {
    int area();
    int area(int escala);
    void escalar(int factor, boolean redondear);
}

class Cuadrado implements Figura {
    int lado;

    int area() { }
    int area(int escala) { }
    void escalar(int factor, boolean redondear) { }
}

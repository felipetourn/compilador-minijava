///[SinErrores]
// Interfaz con metodos sobrecargados y clase que la implementa

interface Figura {
    int area();
    int area(int escala);
    void escalar(int factor, boolean redondear);
}

class Cuadrado implements Figura {
    int lado;

    int area() { return 0; }
    int area(int escala) { return 0; }
    void escalar(int factor, boolean redondear) { }
}

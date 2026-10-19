///[SinErrores]
// Interface que extiende otra interface y clase que la implementa

interface Figura {
    double area();
}

interface FiguraColor extends Figura {
    String color();
}

class Circulo implements FiguraColor {
    double radio;

    Circulo(double radio) {
        this.radio = radio;
    }

    double area() {
        return 3.14;
    }

    String color() {
        return "rojo";
    }
}

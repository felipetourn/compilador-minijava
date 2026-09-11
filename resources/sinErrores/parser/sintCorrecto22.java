///[SinErrores]
interface Forma {
    double area();
    double perimetro();
}

interface FormaColoreada<T> extends Forma {
    void colorear(T color);
    boolean estaColoreada();
}

class Circulo implements Forma {
    double radio;

    public double area() {
        return radio;
    }

    public double perimetro() {
        return radio;
    }
}

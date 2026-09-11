///[SinErrores]
class Calculadora {
    int acumulador = 0;
    int[] historial;
    int[][] matriz;

    public Calculadora(int inicial) {
        acumulador = inicial;
    }

    static int sumar(int a, int b) {
        return a + b;
    }

    void reset() {
        acumulador = 0;
    }

    int obtenerAcumulador() {
        return acumulador;
    }

    Calculadora clonar() {
        return this;
    }
}

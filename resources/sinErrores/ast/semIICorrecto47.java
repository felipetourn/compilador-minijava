// Constructores con distinto numero de parametros y un metodo

class Alfa {
    int x;

    Alfa() {
        this.x = 0;
    }

    Alfa(int x) {
        this.x = x;
    }

    int getX() {
        return this.x;
    }

    int suma(int a, int b) {
        return a + b;
    }
}

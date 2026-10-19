// Clase con constructores, retorno de this y creacion de instancias

class Alfa {
    int x;

    Alfa() {
        this.x = 0;
    }

    Alfa(int x) {
        this.x = x;
    }

    Alfa duplicar() {
        return this;
    }

    Alfa get() {
        return new Alfa();
    }

    int getX() {
        return this.x;
    }
}

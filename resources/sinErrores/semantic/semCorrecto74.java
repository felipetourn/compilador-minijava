///[SinErrores]
// Clase con atributos, metodos, this, null y literales booleanos

class Alfa {
    int x;
    boolean bandera;
    String texto;

    Alfa(int x) {
        this.x = x;
        this.bandera = true;
        this.texto = null;
    }

    int getX() {
        return this.x;
    }

    void setX(int x) {
        this.x = x;
    }

    boolean esPositivo() {
        return this.x > 0;
    }
}

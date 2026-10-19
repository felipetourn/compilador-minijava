///[SinErrores]
// Version minima: clase con constructor, metodo que retorna this, y var local.

class Temperatura {
    private int valor;
    private boolean esCelsius;

    Temperatura(int valor) {
        this.valor = valor;
        this.esCelsius = true;
    }

    Temperatura(int valor, boolean esCelsius) {
        this.valor = valor;
        this.esCelsius = esCelsius;
    }

    public int getValor() {
        return this.valor;
    }

    public Temperatura aF() {
        return new Temperatura(this.valor * 9 / 5 + 32, false);
    }

    public Temperatura aC() {
        return new Temperatura((this.valor - 32) * 5 / 9, true);
    }
}

class Main {
    static void run() {
        var t = new Temperatura(100);
        var f = t.aF();
        var c = f.aC();
    }
}

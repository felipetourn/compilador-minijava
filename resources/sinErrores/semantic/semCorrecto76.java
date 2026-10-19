///[SinErrores]
// Sistema de expresiones aritmeticas con interfaz, herencia, this, null,
// lambdas y operadores mezclados.

interface Expr {
    int evaluar();
}

class Const implements Expr {
    private int valor;

    Const(int valor) {
        this.valor = valor;
    }

    public int evaluar() {
        return this.valor;
    }
}

class Suma implements Expr {
    private Expr izquierda;
    private Expr derecha;

    Suma(Expr izquierda, Expr derecha) {
        this.izquierda = izquierda;
        this.derecha = derecha;
    }

    public int evaluar() {
        return this.izquierda.evaluar() + this.derecha.evaluar();
    }

    public boolean esConstante() {
        return this.izquierda instanceof Const;
    }
}

class Multiplicacion implements Expr {
    private Expr izquierda;
    private Expr derecha;

    Multiplicacion(Expr izquierda, Expr derecha) {
        this.izquierda = izquierda;
        this.derecha = derecha;
    }

    public int evaluar() {
        int a = this.izquierda.evaluar();
        int b = this.derecha.evaluar();
        int r = a * b;
        if (r < 0) {
            r = 0;
        }
        return r;
    }
}

class Main {
    static int total() {
        var e0 = new Const(5);
        var e1 = new Suma(new Const(2), new Const(3));
        var e2 = new Multiplicacion(new Const(4), new Const(6));

        return e0.evaluar() + e1.evaluar() + e2.evaluar();
    }

    static void run() {
        var t = total();
        if (t > 10) {
            while (t > 0) {
                t = t - 1;
            }
        }
    }
}

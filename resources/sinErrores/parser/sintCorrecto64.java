///[SinErrores]
// super (logro Super! E4): llamada al constructor del padre, acceso y llamada como sentencias (asignacion, postfijo,
// llamada encadenada), en expresiones (inicializaciones, retornos, argumentos, binarios, unarios, ternarios, parentesis,
// instanceof, acceso a arreglos), en el for, en la inicializacion de un atributo y dentro de lambdas

interface Op {
    int aplicar(int n);
}

class Base {
    int x;
    boolean b;
    int[] v;
    Base y;

    Base(int n) {
    }

    Base() {
    }

    int m(int a, int c) {
        return a;
    }

    Base n() {
        return this;
    }

    static int s(int a) {
        return a;
    }
}

class Hija extends Base {
    int z = super.x + 1;

    Hija() {
        super(1);
        super.x = 3;
        super.x++;
        super.m(1, 2);
        super.n().m(super.x, super.v[0]);
        super.y.x = 4;
        super.v[0] = 5;
    }

    int usar() {
        var a = super.x;
        int c = 1 + super.x * super.m(a, 2);
        boolean d = !super.b;
        a = super.b ? super.x : 0;
        a = (super.x);
        d = super.y instanceof Base;
        for (super.x = 0; super.x < 3; super.x++) { }
        if (super.b) { }
        while (super.x > 0) super.x--;
        Op f = q -> super.s(q);
        Op g = q -> super.m(q, super.x);
        return super.n().x;
    }
}

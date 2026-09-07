///[SinErrores]
class Calculadora {
    static int evaluar() {
        var a = ((((1 + 2) * 3) - 4) / 5) % 6;
        var b = !(!(!(true)));
        var c = - - - 1;
        var d = + + + 2;
        var e = 1 + 2 * 3 - 4 / 5 % 6 < 7 > 8 <= 9 >= 10 == 11 != 12 && true || false;
        var f = a = b = c = d = e;
        var g = a ? b ? c ? d : e : f : a;
        var h = (a ? b : c) + (d ? e : f);
        var i = new int[1][2][3];
        var j = new int[]{1, 2, 3};
        var k = new int[][]{};
        var l = new Lista<Nodo<Persona>>();
        var m = new Lista<>();
        return 0;
    }

    static void encadenamiento() {
        var x = this.a.b.c.d.e;
        var y = this.a().b().c().d();
        var z = this.a[0][1][2];
        var w = this.a[0].b[1].c[2].d();
        var v = this.a.b()[0].c.d()[1].e++;
        Fabrica.crear().a.b()[0].c++;
    }

    static void anidamiento() {
        if (true) {
            while (true) {
                for (;;) {
                    if (false) {
                        {
                            {
                                ;
                            }
                        }
                    } else {
                        for (var i = 0; i < 1; i++) {
                            while (false)
                                ;
                        }
                    }
                }
            }
        }
    }

    static void lambdasAnidadas() {
        var a = x -> y -> z -> x;
        var b = (p, q) -> (r, s) -> p;
        var c = () -> () -> () -> 0;
        aplicar(x -> x, (a, b) -> a, () -> 1);
        aplicar(aplicar(x -> x));
    }

    static void aplicar(int f) { }
}
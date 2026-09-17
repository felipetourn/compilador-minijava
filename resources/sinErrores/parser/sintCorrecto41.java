///[SinErrores]
// Limites: anidamiento profundo, construcciones vacias, repeticion

class Limites {

    static void parentesisProfundos() {
        var a = ((((((((1))))))));
        var b = ((((x)))).campo;
        var c = (((1 + 2)) * ((3)));
        var d = ((((a1, b1) -> a1)));
    }

    static void genericosProfundos() {
        Caja<Lista<Caja<Lista<Persona>>>> a;
        Caja<Lista<Caja<Lista<Caja<T>>>>> b = null;
        var c = new Caja<Lista<Caja<Lista<Persona>>>>();
    }

    static void arreglosProfundos() {
        var a = new int[1][2][3][4][5];
        var b = new int[][][][]{};
        var c = new int[][][]{ { { 1 } } };
        var d = matriz[0][1][2][3];
        int[][][][] e;
    }

    static void cadenasLargas() {
        var a = this.b.c.d.e.f.g.h;
        var b = m1().m2().m3().m4().m5();
        var c = a1[0][1].b1[2].c1().d1[3].e1;
        Fabrica.crear().a().b().c().d();
    }

    static void expresionesLargas() {
        var a = 1 + 2 + 3 + 4 + 5 + 6 + 7 + 8 + 9 + 10;
        var b = a1 && b1 && c1 || d1 && e1 || f1;
        var c = -(-(-1));
        var d = !(!(!flag));
        var e = p ? q : r ? s : t ? u : v;
    }

    static void lambdasProfundas() {
        var a = p -> q -> r -> s -> t -> p;
        var b = (a1, b1) -> (c1, d1) -> a1;
        aplicar(x -> aplicar(y -> aplicar(z -> z)));
    }

    static void vacios() {
        ;
        ;;;
        { }
        { { } }
        { { { } } }
        while (flag) ;
        if (flag) ;
        for (;;) ;
        metodo();
        var a = new int[]{};
        var b = new int[][]{};
    }

    static void anidamientoDeControl() {
        if (a1) if (b1) if (c1) while (d1) for (;;) { contador++; }
        while (a1) { while (b1) { while (c1) { ; } } }
        for (var i = 0; i < 1; i++) for (var j = 0; j < 1; j++) for (var k = 0; k < 1; k++) ;
    }
}

class Vacia1 { }
class Vacia2 { }
class Vacia3 { }
interface IVacia1 { }
interface IVacia2 { }
class ConUnAtributo { int a; }
interface ConUnMetodo { void m(); }

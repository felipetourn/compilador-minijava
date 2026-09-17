///[SinErrores]
// Expresiones parentizadas: el caso hermano de las lambdas

class Parentesis {

    static void simples() {
        var a = (x);
        var b = (1);
        var c = (true);
        var d = (null);
        var e = ("texto");
        var f = ('z');
        var g = (this);
    }

    static void conOperadores() {
        var a = (1 + 2);
        var b = (1 + 2) * 3;
        var c = 3 * (1 + 2);
        var d = (-1);
        var e = (!flag);
        var f = (+x);
        var g = (a > b);
        var h = (a ? b : c);
        var i = (a = b);
    }

    static void anidadas() {
        var a = ((1));
        var b = ((((x))));
        var c = ((1 + 2) * (3 - 4));
        var d = (((a + b)) * ((c)));
    }

    static void conReferencias() {
        var a = (x).campo;
        var b = (x).metodo();
        var c = (x)[0];
        var d = (x).campo[0].metodo();
        var e = (Fabrica.crear());
        var f = (Fabrica.crear()).iniciar();
        var g = (this.campo);
        var h = (new Caja());
        var i = (new Caja()).usar();
        var j = (new int[]{1, 2})[0];
        var k = (x)++;
    }

    static void comoArgumento() {
        metodo((1 + 2));
        metodo((x), (y));
        metodo((x) + (y));
    }
}

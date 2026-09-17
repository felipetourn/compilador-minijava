///[SinErrores]
// Declaraciones de variables locales: var y forma clasica

class Declaraciones {

    static void conVar() {
        var a = 1;
        var b = true;
        var c = 'z';
        var d = 1.5f;
        var e = 2.5;
        var f = "texto";
        var g = null;
        var h = new Persona();
        var i = new int[]{ 1 };
        var j = metodo();
        var k = Fabrica.crear();
        var l = this.campo;
        var m = x + 1;
        var n = flag ? 1 : 2;
        var o = x -> x;
        var p = (a1, b1) -> a1;
        var q = a1 = b1;
    }

    static void clasicaSimple() {
        int a;
        boolean b;
        char c;
        float d;
        double e;
        Persona f;
        Lista<Persona> g;
        Caja<Lista<T>> h;
        T i;
        int[] j;
        int[][] k;
        Persona[] l;
        Lista<T>[] m;
        T[] n;
    }

    static void clasicaConInicializacion() {
        int a = 1;
        boolean b = true;
        char c = 'z';
        float d = 1.5f;
        double e = 2.5;
        Persona f = null;
        Persona g = new Persona();
        Lista<Persona> h = new Lista<>();
        T i = null;
        int[] j = new int[3];
        int[][] k = new int[][]{ { 1 } };
        int l = metodo();
        int m = x + 1 * 2;
        int n = flag ? 1 : 2;
    }

    static void clasicaMultiple() {
        int a, b, c;
        int d = 1, e = 2, f = 3;
        int g, h = 2, i;
        int j = 1, k, l = 3;
        Persona m, n = null, o;
        Lista<Persona> p, q = null;
        int[] r, s = new int[1], t;
        T u, v = null;
        boolean w = true, x1 = false;
    }

    static void mezcladas() {
        int a = 1;
        var b = a;
        int c = a + b;
        var d = c;
        Persona e = null, f = new Persona();
        var g = e;
    }
}

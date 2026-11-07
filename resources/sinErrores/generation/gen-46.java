///<a:x5>&<b:5x>&<c:-12y>&<d:y-12>&<e:0>&<f:-2147483648>&<g:2147483647>&<h:nullz>&<i:znull>&<j:cq>&<k:qc>&<l:ab>&<m:1a2b3>&<n:>&<o:3>&<p:0>&<q:4>&<r:0>&<s:10>&<t:0>&<u:3>&<v:0>&<w:6>&exitosamente
// Concatenacion sin String intermedio y ciclos con la condicion al final: String con int a ambos lados (positivo, negativo, cero y los extremos), con null a ambos lados, con char a ambos lados, dos Strings, cadena de concatenaciones mezcladas y String vacio; while, for clasico y for de iteradores con varias vueltas y con cero vueltas (la condicion falsa de entrada no ejecuta el cuerpo), y for sin condicion que sale con return
class Caja {
    int v;

    Caja(int x)
    {
        v = x;
    }
}

class Rango implements MiniIterable<Caja> {
    int desde;
    int actual;
    int fin;

    Rango(int d, int h)
    {
        desde = d;
        fin = h;
    }

    void start()
    {
        actual = desde;
    }

    boolean hasNext()
    {
        return actual < fin;
    }

    Caja next()
    {
        var c = new Caja(actual);
        actual = actual + 1;
        return c;
    }
}

class Init {
    static void mostrar(String etiqueta, String s)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printS(s);
        System.printSln(">");
    }

    static void mostrarI(String etiqueta, int i)
    {
        Init.mostrar(etiqueta, "" + i);
    }

    static int sinCondicion()
    {
        int n = 0;
        for (;;) {
            n = n + 2;
            if (n > 5) {
                return n;
            }
        }
    }

    static void main()
    {
        int cinco = 5;
        int menos = 0 - 12;
        int nueve = 999999999;
        String nada = null;
        char c = 'c';
        Init.mostrar("a", "x" + cinco);
        Init.mostrar("b", cinco + "x");
        Init.mostrar("c", menos + "y");
        Init.mostrar("d", "y" + menos);
        Init.mostrarI("e", cinco - cinco);
        Init.mostrarI("f", -nueve * 2 - 147483650);
        Init.mostrarI("g", nueve * 2 + 147483649);
        Init.mostrar("h", nada + "z");
        Init.mostrar("i", "z" + nada);
        Init.mostrar("j", c + "q");
        Init.mostrar("k", "q" + c);
        String a = "a";
        Init.mostrar("l", a + "b");
        Init.mostrar("m", 1 + a + 2 + "b" + 3);
        Init.mostrar("n", "" + "");
        int w = 0;
        while (w < 3) {
            w++;
        }
        Init.mostrarI("o", w);
        int w0 = 0;
        while (w0 > 3) {
            w0++;
        }
        Init.mostrarI("p", w0);
        int f = 0;
        for (int i = 0; i < 4; i++) {
            f++;
        }
        Init.mostrarI("q", f);
        int f0 = 0;
        for (int i = 10; i < 4; i++) {
            f0++;
        }
        Init.mostrarI("r", f0);
        int suma = 0;
        for (Caja k : new Rango(1, 5)) {
            suma = suma + k.v;
        }
        Init.mostrarI("s", suma);
        int vacio = 0;
        for (Caja k : new Rango(3, 3)) {
            vacio = vacio + 1;
        }
        Init.mostrarI("t", vacio);
        int veces = 0;
        for (Caja k : new Rango(0, 3)) {
            veces = veces + 1;
        }
        Init.mostrarI("u", veces);
        int i0 = 0;
        Init.mostrarI("v", i0);
        Init.mostrarI("w", Init.sinCondicion());
    }
}

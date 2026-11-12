///<a:3>&<b:6>&<c:0>&<d:3>&<e:0>&<f:2>&<g:18>&<h:hola>&<i:true>&<j:11>&<k:2.0>&<l:4.5>&<m:97>&<n:2>&exitosamente
// Inicializadores de arreglos: elementos con expresiones, vacio, coma final, .length encadenado, matriz con filas de distinto largo (una vacia), Strings y null, lambdas, coercion de int a float, char en int[] y objetos
interface Op {
    int aplicar(int x);
}

class Caja {
    int v;

    Caja(int x)
    {
        v = x;
    }
}

class Init {
    static int m()
    {
        return 5;
    }

    static void mostrarI(String etiqueta, int v)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printI(v);
        System.printSln(">");
    }

    static void mostrarS(String etiqueta, String v)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printS(v);
        System.printSln(">");
    }

    static void mostrarB(String etiqueta, boolean v)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printB(v);
        System.printSln(">");
    }

    static void mostrarF(String etiqueta, float v)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printF(v);
        System.printSln(">");
    }

    static void main()
    {
        int[] v = new int[]{ 1, 2, 3 };
        Init.mostrarI("a", v.length);
        Init.mostrarI("b", v[0] + v[1] + v[2]);
        int[] e = new int[]{ };
        Init.mostrarI("c", e.length);
        Init.mostrarI("d", new int[]{ 1, 2, 3, }.length);
        int[][] mat = new int[][]{ { }, { 1, 2 }, { 3 + 1, Init.m() + 6 } };
        Init.mostrarI("e", mat[0].length);
        Init.mostrarI("f", mat[1].length);
        Init.mostrarI("g", mat[1][0] + mat[1][1] + mat[2][0] + mat[2][1]);
        String[] textos = new String[]{ "hola", null };
        Init.mostrarS("h", textos[0]);
        Init.mostrarB("i", textos[1] == null);
        Op[] fs = new Op[]{ x -> x, y -> y + 1 };
        Init.mostrarI("j", fs[0].aplicar(5) + fs[1].aplicar(5));
        float[] fl = new float[]{ 2, 1.5f + 3 };
        Init.mostrarF("k", fl[0]);
        Init.mostrarF("l", fl[1]);
        int[] cs = new int[]{ 'a' };
        Init.mostrarI("m", cs[0]);
        Caja[] cajas = new Caja[]{ new Caja(1), new Caja(2) };
        Init.mostrarI("n", cajas[1].v);
    }
}

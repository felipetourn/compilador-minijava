///<a:-1294967299>&<b:3.0>&<c:0.3333333>&<d:0.3>&<e:true>&<f:7.0>&<g:0.5>&<h:5>&<i:false>&<j:true>&<k:true>&<l:98>&<m:4>&<n:7>&<o:si>&<p:no>&<q:5>&<r:3>&<s:false>&<t:true>&<u:-2147483648>&<v:-1>&<w:NaN>&exitosamente
// Optimizacion de constantes: aritmetica entera constante con desborde (como en Java), operaciones float constantes que coinciden con las calculadas en ejecucion, int constante convertido a float, ternario constante int/float (0.5 y no 0), menos unario, negacion y comparaciones constantes, char mas int, ternarios con condicion constante y ramas no constantes, if con condicion constante (con y sin else), while (true) y for con condicion true que terminan con return, && y || con el izquierdo constante (el derecho no se evalua), el minimo int armado con constantes, resto negativo y resto float por cero
class Init{
    static void mostrarI(String etiqueta, int i)
    {
        System.printS("<" + etiqueta + ":");
        System.printI(i);
        System.printSln(">");
    }

    static void mostrarF(String etiqueta, float f)
    {
        System.printS("<" + etiqueta + ":");
        System.printF(f);
        System.printSln(">");
    }

    static void mostrarB(String etiqueta, boolean b)
    {
        System.printS("<" + etiqueta + ":");
        System.printB(b);
        System.printSln(">");
    }

    static boolean efecto()
    {
        System.printSln("<efecto>");
        return true;
    }

    static int hastaCinco()
    {
        int i = 0;
        while (true) {
            i++;
            if (i == 5) {
                return i;
            }
        }
    }

    static int hastaTres()
    {
        for (int i = 0; true; i++) {
            if (i == 3) {
                return i;
            }
        }
    }

    static void main()
    {
        Init.mostrarI("a", 999999999 * 3);
        Init.mostrarF("b", 1.5f * 2);
        Init.mostrarF("c", 1.0f / 3);
        Init.mostrarF("d", 0.1f + 0.2f);
        float uno = 0.1f;
        Init.mostrarB("e", (uno + 0.2f) == (0.1f + 0.2f));
        float siete = 3 + 4;
        Init.mostrarF("f", siete);
        Init.mostrarF("g", (true ? 1 : 2.0f) / 2);
        Init.mostrarI("h", -(-5));
        Init.mostrarB("i", !true);
        Init.mostrarB("j", 3 < 5);
        Init.mostrarB("k", 'a' == 97);
        Init.mostrarI("l", 'a' + 1);
        int v = 4;
        Init.mostrarI("m", true ? v : v * 2);
        Init.mostrarI("n", false ? v : v + 3);
        if (true) {
            System.printSln("<o:si>");
        }
        if (1 > 2) {
            System.printSln("<o:mal>");
        } else {
            System.printSln("<p:no>");
        }
        Init.mostrarI("q", Init.hastaCinco());
        Init.mostrarI("r", Init.hastaTres());
        Init.mostrarB("s", false && Init.efecto());
        Init.mostrarB("t", true || Init.efecto());
        Init.mostrarI("u", -999999999 * 2 - 147483650);
        Init.mostrarI("v", -7 % 2);
        Init.mostrarF("w", 1.0f % 0.0f);
    }
}

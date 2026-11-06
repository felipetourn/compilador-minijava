///<a0>&<n-7>&<-10>&<-2147483648>&<2147483647>&<10,100,9>&<xnull>&<nullnull>&<c=z>&<ab>&<98x>&<3a12>&<x3>&<>&<01234>&<Init1>&<v56>&<t1>&exitosamente
// Logro Floats y Coercion (concatenacion de Strings): String con int (cero, negativos, el minimo y el maximo int (armados con aritmetica porque los literales tienen hasta 9 digitos), varios digitos), con null (variable y literal), con char a ambos lados, char + int antes del String (suma, como en Java), concatenaciones encadenadas que asocian a izquierda, String vacio, acumulacion dentro de un ciclo, el resultado de un toString, un postfijo y un ternario
class Init{
    static void mostrar(String s)
    {
        System.printS("<");
        System.printS(s);
        System.printSln(">");
    }

    static void main()
    {
        Init.mostrar("a" + 0);
        Init.mostrar("n" + (-7));
        Init.mostrar("" + (-10));
        int nueve = 999999999;
        Init.mostrar("" + (-nueve * 2 - 147483650));
        Init.mostrar("" + (nueve * 2 + 147483649));
        Init.mostrar("" + 10 + "," + 100 + "," + 9);
        String s = null;
        Init.mostrar("x" + s);
        Init.mostrar(s + null);
        char c = 'z';
        Init.mostrar("c=" + c);
        Init.mostrar('a' + "b");
        Init.mostrar('a' + 1 + "x");
        Init.mostrar(1 + 2 + "a" + 1 + 2);
        Init.mostrar("x" + (1 + 2));
        Init.mostrar("" + "");
        String acc = "";
        for (int i = 0; i < 5; i++) {
            acc = acc + i;
        }
        Init.mostrar(acc);
        Init.mostrar(new Init().toString() + 1);
        int v = 5;
        Init.mostrar("v" + v++ + v);
        Init.mostrar("t" + (true ? 1 : 2));
    }
}

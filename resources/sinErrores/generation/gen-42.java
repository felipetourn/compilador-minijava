///<a:true>&<b:true>&<c:true>&<d:true>&<e:true>&<f:true>&<g:false>&<h:true>&<i:false>&<j:false>&<k:false>&<l:true>&<m:true>&<n:true>&<o:true>&<p:false>&exitosamente
// Logro Floats y Coercion (comparaciones de floats): menor, menor o igual, mayor y mayor o igual con operandos int y char convertidos, igualdad de 0.1 + 0.2 y 0.3 en float, -0 igual a 0, NaN (distinto de si mismo y desordenado: todas las comparaciones dan false salvo !=), comparacion de ints sin cambios, floats consecutivos y negativos. Un operando pasa por un metodo identidad para que la comparacion no se calcule en compilacion
class Init{
    static void mostrar(String etiqueta, boolean b)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printB(b);
        System.printSln(">");
    }

    static float f(float x)
    {
        return x;
    }

    static int i(int x)
    {
        return x;
    }

    static char c(char x)
    {
        return x;
    }

    static void main()
    {
        float n = 0.0f / 0.0f;
        Init.mostrar("a", Init.f(1.5f) < 2);
        Init.mostrar("b", Init.f(2.0f) <= 2);
        Init.mostrar("c", Init.i(3) > 2.5f);
        Init.mostrar("d", Init.f(2.5f) >= 2.5f);
        Init.mostrar("e", Init.f(0.1f) + 0.2f == 0.3f);
        Init.mostrar("f", Init.f(-0.0f) == 0.0f);
        Init.mostrar("g", n == n);
        Init.mostrar("h", n != n);
        Init.mostrar("i", n < 1);
        Init.mostrar("j", n >= 1);
        Init.mostrar("k", 1 > n);
        Init.mostrar("l", Init.c('a') < 97.5f);
        Init.mostrar("m", Init.i(3) < 5);
        Init.mostrar("n", Init.f(1.0000001f) > 1.0f);
        Init.mostrar("o", Init.f(-2.0f) < -1.0f);
        Init.mostrar("p", Init.f(0.1f) != 0.1f);
    }
}

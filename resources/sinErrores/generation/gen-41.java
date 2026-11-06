///<a:0.3>&<b:1.000166E-4>&<c:10.0>&<d:0.3333333>&<e:0.5>&<f:3.0>&<g:1.5>&<h:-1.5>&<i:Infinity>&<j:-Infinity>&<k:NaN>&<l:Infinity>&<m:0.0>&<n:97.5>&<o:1.0>&<p:9.0>&<q:2.0>&<r:3.5>&<s:99.999>&<t:0.0>&<u:3.333333E9>&<v:1.677722E7>&exitosamente
// Logro Floats y Coercion (operaciones con floats): suma con redondeo (0.1 + 0.2), resta con cancelacion, producto, division y resto (tambien con negativo) con operandos int o char convertidos, division entera sin cambios, division por cero (infinitos y NaN), desborde a infinito, subdesborde a cero, acumulacion en un ciclo, ternario int/float dentro de una suma, -0 + 0 y el redondeo de 2^24 + 1
class Init{
    static void mostrar(String etiqueta, float f)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printF(f);
        System.printSln(">");
    }

    static void main()
    {
        boolean b = true;
        float acumulado = 0;
        for (int i = 0; i < 10; i++) {
            acumulado = acumulado + 0.1f;
        }
        float g = -3;
        Init.mostrar("a", 0.1f + 0.2f);
        Init.mostrar("b", 1.0f - 0.9999f);
        Init.mostrar("c", 2.5f * 4);
        Init.mostrar("d", 1.0f / 3.0f);
        Init.mostrar("e", 1 / 2.0f);
        Init.mostrar("f", 7 / 2);
        Init.mostrar("g", 5.5f % 2.0f);
        Init.mostrar("h", -5.5f % 2.0f);
        Init.mostrar("i", 1.0f / 0.0f);
        Init.mostrar("j", -1.0f / 0.0f);
        Init.mostrar("k", 0.0f / 0.0f);
        Init.mostrar("l", 3.4028235e38f * 2);
        Init.mostrar("m", 1.4e-45f / 2);
        Init.mostrar("n", 'a' + 0.5f);
        Init.mostrar("o", acumulado);
        Init.mostrar("p", g * g);
        Init.mostrar("q", (b ? 1 : 2.5f) + 1);
        Init.mostrar("r", 1.5f + 2);
        Init.mostrar("s", 100.0f - 0.001f);
        Init.mostrar("t", -0.0f + 0.0f);
        Init.mostrar("u", 1e10f / 3);
        Init.mostrar("v", 16777216.0f + 1);
    }
}

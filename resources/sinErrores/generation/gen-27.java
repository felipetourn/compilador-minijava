///9891&9892&9893&9894&9895&9896&9897&9898&exitosamente
// Logro Fors! E5 (for clasico): inicializacion con var, con tipo y con asignacion, actualizacion con postfijo y con asignacion (su valor se descarta), cuerpo sin llaves y vacio, for anidados con locales en el cuerpo, for sin condicion que sale con return, return dentro del for con locales vivas, y locales declaradas antes y despues de un for intactas
class Init{
    static int primero(int[] a, int x)
    {
        for (var i = 0; i < a.length; i++)
        {
            var actual = a[i];
            if (actual == x)
            {
                return i;
            }
        }
        return 0 - 1;
    }

    static int contar()
    {
        var n = 0;
        for (;;)
        {
            n = n + 1;
            if (n == 5)
            {
                return n;
            }
        }
    }

    static void main()
    {
        var s = 0;
        for (var i = 0; i < 4; i++) s = s + i;
        debugPrint(s + 9885);
        var t = 0;
        for (int i = 1; i <= 9; i = i + 2)
        {
            var doble = i * 2;
            t = t + doble;
        }
        debugPrint(t + 9842);
        var k = 0;
        for (k = 10; k > 0; k--) { }
        debugPrint(k + 9893);
        var p = 0;
        for (var i = 0; i < 3; i++)
        {
            for (var j = 0; j < 3; j++)
            {
                var prod = i * j;
                p = p + prod;
            }
        }
        debugPrint(p + 9885);
        var a = new int[5];
        a[3] = 7;
        debugPrint(Init.primero(a, 7) + 9892);
        debugPrint(Init.contar() + 9891);
        var antes = 9897;
        for (var i = 0; i < 2; i++) { }
        var despues = 9898;
        debugPrint(antes);
        debugPrint(despues);
    }
}

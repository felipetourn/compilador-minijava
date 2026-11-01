///1105&1206&1307&1408&1509&exitosamente
// Llamadas estaticas con parametros y retorno, variables locales en bloques hermanos, declaradores multiples y return desde un bloque anidado
class Calc {
    static int suma(int a, int b)
    {
        return a + b;
    }

    static int resta(int a, int b)
    {
        var r = a - b;
        {
            var t = r;
            return t;
        }
    }

    static int producto(int a, int b, int c)
    {
        int p = a * b, q = c;
        return p + q;
    }
}

class Init{
    static void main()
    {
        debugPrint(Calc.suma(1100, 5));
        debugPrint(Calc.resta(1210, 4));
        {
            var x = 1300;
            debugPrint(x + 7);
        }
        {
            var y = 1400;
            debugPrint(Calc.producto(2, 700, y - 1392));
        }
        int u;
        u = 1509;
        debugPrint(u);
    }
}

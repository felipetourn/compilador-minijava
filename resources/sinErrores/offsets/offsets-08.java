///Aa.m/1@a:8=L0&Aa.m/1@p:8=P4&Aa.m/1@b:10=L-1&Aa.m/1@x:10=A1&Aa.m/1@a:10=L0&Aa.m/1@c:13=L-1&Aa.m/1@d:14=L-2&Aa.m/1@c:14=L-1&Aa.m/1@e:14=L-3&Aa.m/1@f:16=L-1&Aa.m/1@a:16=L0&Aa.estatico/0@g:21=L0&Aa.estatico/0@h:21=L-1&Aa.estatico/0@i:22=L-2&Aa.estatico/0@i:23=L-2&Aa.estatico/0@h:23=L-1&Aa.estatico/0@j:25=L-3&Aa.estatico/0@i:25=L-2&Aa.estatico/0@i:26=L-2&Aa.estatico/0@j:26=L-3&Aa.conRetorno/1@k:32=L0&Aa.conRetorno/1@q:32=P4&Aa.conRetorno/1@l:34=L-1&Aa.conRetorno/1@k:34=L0&Aa.conRetorno/1@l:35=L-1&Aa.conRetorno/1@q:37=P4
// Variables locales: offsets 0, -1, -2 segun las vivas, reuso en bloques hermanos, declaradores multiples, while y for; y usos resueltos a locales, parametros y atributos
class Aa {
    int x;

    void m(int p)
    {
        var a = p;
        {
            var b = x + a;
        }
        {
            var c = 2;
            int d = c, e;
        }
        var f = a;
    }

    static void estatico()
    {
        int g = 1, h = g;
        var i = 0;
        while (i < h)
        {
            var j = i;
            i = j + 1;
        }
    }

    int conRetorno(int q)
    {
        for (var k = 0; k < q; k = k + 1)
        {
            var l = k;
            debugPrint(l);
        }
        return q;
    }
}

class Init{
    static void main()
    { }
}

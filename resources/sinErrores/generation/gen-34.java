///9981&9982&9983&generico&9984&9985&exitosamente
// Ejecucion de metodos genericos: de instancia, estatico, con dos parametros de tipo, con un String y con argumentos de tipo explicitos
class Caja {
    int v;

    Caja(int x)
    {
        v = x;
    }
}

class Aa {
    <T> T identidad(T x)
    {
        return x;
    }

    static <T> T est(T x)
    {
        return x;
    }

    <T, U> U segundo(T a, U b)
    {
        return b;
    }
}

class Init{
    static void main()
    {
        var a = new Aa();
        Caja c = a.identidad(new Caja(9981));
        debugPrint(c.v);
        debugPrint(Aa.est(new Caja(9982)).v);
        debugPrint(a.segundo("x", new Caja(9983)).v);
        String s = a.identidad("generico");
        System.printSln(s);
        Caja d = a.<Caja>identidad(new Caja(9984));
        debugPrint(d.v);
        debugPrint(Aa.<Caja>est(new Caja(9985)).v);
    }
}

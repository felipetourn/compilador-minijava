///9921&9922&9923&9924&9925&9926&9927&9928&9929&9930&exitosamente
// Logro Fors! E5 (for de iteradores): start, hasNext y next de MiniIterable; variable con tipo declarado y con var, locales en el cuerpo, for anidados, return dentro del cuerpo, subclase que redefine next con super, interfaz que extiende MiniIterable con cero iteraciones, locales antes y despues intactas, y el mismo iterable recorrido dos veces (start reinicia)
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
        actual = 0;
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

class RangoDoble extends Rango {
    RangoDoble(int d, int h)
    {
        super(d, h);
    }

    Caja next()
    {
        var c = super.next();
        c.v = c.v * 2;
        return c;
    }
}

interface Fuente extends MiniIterable<Caja> {
    int total();
}

class Vacio implements Fuente {
    void start()
    { }

    boolean hasNext()
    {
        return false;
    }

    Caja next()
    {
        return null;
    }

    int total()
    {
        return 9927;
    }
}

class Init{
    static int buscar(MiniIterable<Caja> it, int x)
    {
        for (var c : it)
        {
            var actual = c.v;
            if (actual == x)
            {
                return actual * 10;
            }
        }
        return 0;
    }

    static void main()
    {
        var s = 0;
        for (Caja c : new Rango(3, 6)) s = s + c.v;
        debugPrint(s + 9909);
        var t = 0;
        for (var c : new Rango(1, 4))
        {
            var doble = c.v * 2;
            t = t + doble;
        }
        debugPrint(t + 9910);
        var p = 0;
        for (var a : new Rango(0, 3))
        {
            for (var b : new Rango(0, 3))
            {
                p = p + (a.v * b.v);
            }
        }
        debugPrint(p + 9914);
        debugPrint(Init.buscar(new Rango(0, 10), 7) + 9854);
        var u = 0;
        for (var c : new RangoDoble(1, 3)) u = u + c.v;
        debugPrint(u + 9919);
        var antes = 9928;
        Fuente f = new Vacio();
        var z = 0;
        for (var c : f) z = z + 1;
        debugPrint(z + 9926);
        debugPrint(f.total());
        var despues = 9929;
        debugPrint(antes);
        debugPrint(despues);
        var r = new Rango(2, 4);
        var q = 0;
        for (var c : r) q = q + c.v;
        for (var c : r) q = q + c.v;
        debugPrint(q + 9920);
    }
}

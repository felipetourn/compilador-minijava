///9901&9902&9904&9903&9905&9906&9907&9910&9908&9909&9911&9912&exitosamente
// Llamadas a traves de interfaces (selector coloring de los metodos de interfaz): clase que implementa dos interfaces, clase que implementa solo una (hueco en su VT), interfaz que extiende a otra, subclase de una clase que implementa con una redefinicion, e iteracion manual de MiniIterable
interface Ii {
    int a();
}

interface Jj {
    int b();
}

interface Kk extends Ii {
    int c();
}

class Xx implements Ii, Jj {
    int a()
    {
        return 9901;
    }

    int b()
    {
        return 9902;
    }

    int propio()
    {
        return 9903;
    }
}

class Yy implements Jj {
    int b()
    {
        return 9904;
    }

    int otro()
    {
        return 9905;
    }
}

class Zz implements Kk {
    int a()
    {
        return 9906;
    }

    int c()
    {
        return 9907;
    }
}

class Ww extends Xx {
    int b()
    {
        return 9908;
    }

    int extra()
    {
        return 9909;
    }
}

class Caja {
    int v;

    Caja(int x)
    {
        v = x;
    }
}

class Rango implements MiniIterable<Caja> {
    int actual;
    int fin;

    Rango(int desde, int hasta)
    {
        actual = desde;
        fin = hasta;
    }

    void start()
    { }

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

class Init{
    static void main()
    {
        Ii i1 = new Xx();
        debugPrint(i1.a());
        Jj j1 = new Xx();
        debugPrint(j1.b());
        Jj j2 = new Yy();
        debugPrint(j2.b());
        var x = new Xx();
        debugPrint(x.propio());
        var y = new Yy();
        debugPrint(y.otro());
        Kk k = new Zz();
        debugPrint(k.a());
        debugPrint(k.c());
        Ii i2 = new Zz();
        debugPrint(i2.a() + 4);
        Jj j3 = new Ww();
        debugPrint(j3.b());
        var w = new Ww();
        debugPrint(w.extra());
        debugPrint(w.propio() + 8);
        MiniIterable<Caja> it = new Rango(3, 6);
        it.start();
        var s = 0;
        while (it.hasNext())
        {
            var c = it.next();
            s = s + c.v;
        }
        debugPrint(s + 9900);
    }
}

///Xx.toString/0=0&Xx.a/0=1&Xx.b/0=2&Xx.propio/0=3&Xx#=4&Yy.toString/0=0&Yy.b/0=2&Yy.otro/0=3&Yy#=4&Zz.a/0=1&Zz.c/0=2&Zz#=3&Ww.a/0=1&Ww.b/0=2&Ww.propio/0=3&Ww.extra/0=4&Ww#=5&Rango.start/0=1&Rango.next/0=2&Rango.hasNext/0=3&Rango#=4
// Metodos de interfaz en la VT (selector coloring): cada selector de interfaz tiene el mismo offset en todas las clases que lo implementan; Yy deja un hueco en 1 porque b comparte grupo con a en Xx; Kk extiende a Ii y c reusa el color de b porque nunca conviven; los metodos propios van despues del mayor color; la subclase Ww conserva el layout y agrega al final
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
    { }
}

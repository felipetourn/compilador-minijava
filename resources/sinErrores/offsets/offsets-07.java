///Aa.Aa/1.x=4&Aa.estatico/2.a=4&Aa.estatico/2.b=3&Aa.instancia/2.a=5&Aa.instancia/2.b=4&Bb.m/3.c=6&Bb.m/3.d=5&Bb.m/3.e=4&Bb.otro/1.f=3
// Parametros: offsets en unidades estaticas, de instancia y constructores, en una clase y en una subclase
class Aa {
    Aa()
    { }

    Aa(int x)
    { }

    static void estatico(int a, int b)
    { }

    int instancia(int a, int b)
    {
        return a + b;
    }
}

class Bb extends Aa {
    void m(char c, boolean d, int e)
    { }

    static void otro(int f)
    { }
}

class Init{
    static void main()
    { }
}

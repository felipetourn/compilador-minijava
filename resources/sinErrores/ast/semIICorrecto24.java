// Sentencias de llamada: con y sin receptor, estaticas, predefinidas, creaciones, cadenas que terminan en llamada, resultado descartado y ++/-- (decision propia)
class A1 {
    int x;

    int m1()
    {
        return 1;
    }

    void m2(int a)
    {
    }

    static void m3()
    {
    }

    A1 yo()
    {
        return this;
    }

    void m4(A1 a, int[] v)
    {
        m1();
        m2(3);
        a.m2(x);
        A1.m3();
        System.printIln(x);
        System.println();
        new A1();
        new A1().m1();
        a.yo().yo().m2(1);
        this.m1();
        "hola".toString();
        x++;
        v[0]--;
        a.x++;
    }
}

class Init{
    static void main()
    { }
}

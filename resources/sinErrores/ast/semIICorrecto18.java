// Llamadas a metodos sin receptor en contextos de expresion: argumentos conformes, null, this, metodos heredados, static desde instancia y desde static, resultado como argumento y operando
class A1 {
    int m1(int x, String s)
    {
        return x;
    }

    A1 m2(Object o)
    {
        return null;
    }

    static int m3()
    {
        return 1;
    }

    void m4()
    {
        var a = m1(1, "hola");
        int b = m1(m1(2, null), "a") + 1;
        A1 c = m2("texto");
        c = m2(this);
        b = m3();
        boolean d = (m1(b, "x")) > 0;
    }

    static int m5()
    {
        return m3();
    }
}

class B1 extends A1 {
    int m6()
    {
        return m1(3, "heredado");
    }
}

class Init{
    static void main()
    { }
}

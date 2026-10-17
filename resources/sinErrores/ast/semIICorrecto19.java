// Llamadas a metodos estaticos mediante el nombre de una clase: propia, otra clase, heredado, predefinido (System.read), como operando y desde un metodo static
class A1 {
    static int m1(int x)
    {
        return x;
    }

    void m2()
    {
        int a = A1.m1(3);
        var b = B1.m3("hola") + A1.m1(a);
        var c = System.read();
        a = C1.m1(c);
    }

    static int m4()
    {
        return A1.m1(1);
    }
}

class B1 {
    static int m3(String s)
    {
        return 1;
    }
}

class C1 extends A1 { }

class Init{
    static void main()
    { }
}

// Expresiones parentizadas: simples, anidadas, como operando, en condiciones y del lado derecho
class A1 {
    void m1(int a, boolean c)
    {
        var x = (a + 1) * 2;
        boolean b = ((x > 3)) && (c || !c);
        if ((b)) a = (x);
        while (((a) < 10)) a = (a) + 1;
    }
}

class Init{
    static void main()
    { }
}

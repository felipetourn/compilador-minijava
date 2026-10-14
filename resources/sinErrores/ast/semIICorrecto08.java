// Locales var inicializadas con atributos, parametros y otras locales; una local oculta a un atributo
class A1 {
    int c;
    boolean x;

    void m1(char p)
    {
        var c = c;
        var x = 1;
        var y = p;
        var z = x;
    }

    static void m2(int q)
    {
        var a = q;
        var b = a;
    }
}

class Init{
    static void main()
    { }
}

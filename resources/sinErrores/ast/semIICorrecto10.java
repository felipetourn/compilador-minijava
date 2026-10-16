// Inicializaciones de locales con tipo: literales, null, subtipos, declaradores previos y atributos ocultados
class A1 {
    int c;

    void m1(B2 y)
    {
        int a = 1, b = a;
        A1 x = y;
        Object o = null;
        int c = c;
        char d = 'z';
        boolean e = false;
    }
}

class B2 extends A1 {
}

class Init{
    static void main()
    { }
}

// Lambdas sin captura ni this implicito: miembros de instancia a traves del parametro y de una creacion, metodo estatico sin receptor, lambda en un constructor, parametro con el nombre de un atributo y lambda anidada que usa solo su parametro
interface Op1 {
    int apply(int x);
}

interface Curry {
    Op1 apply(int x);
}

interface ToInt {
    int f(A1 o);
}

interface Usar {
    void usar(A1 o);
}

class A1 {
    int a;

    A1()
    {
        Op1 f = x -> x + 1;
    }

    int m2(int y)
    {
        return y + a;
    }

    void m3() { }

    static int doble(int n)
    {
        return n * 2;
    }

    void m1()
    {
        ToInt t = o -> o.m2(o.a);
        Usar u = o -> o.m3();
        Usar w = o -> o.a = 4;
        Op1 h = x -> new A1().m2(x);
        Op1 d = x -> doble(x) + A1.doble(x);
        Op1 sombra = a -> a;
        Curry c = p -> q -> q * 2;
        int r = m2(a);
    }
}

class Init{
    static void main()
    { }
}

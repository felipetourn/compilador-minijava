///[Error:b|6]
// Foreach con tipo declarado mas especifico que el tipo del elemento - ln: 6
class A1 {
    void m1(ListaA l)
    {
        for (B1 b : l) { }
    }
}

class B1 extends A1 { }

class ListaA implements MiniIterable<A1> {
    void start() { }

    A1 next()
    {
        return null;
    }

    boolean hasNext()
    {
        return false;
    }
}

class Init{
    static void main()
    { }
}

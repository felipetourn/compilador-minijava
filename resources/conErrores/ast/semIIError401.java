///[Error:f|6]
// Foreach con tipo declarado float sobre elementos String: no hay coercion de referencias a primitivos - ln: 6
class A1 {
    void m1(Lista<String> l)
    {
        for (float f : l) { }
    }
}

class Lista<E> implements MiniIterable<E> {
    void start() { }

    E next()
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

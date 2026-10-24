///[Error:crear|11]
// Foreach sobre la llamada a un metodo generico sin argumentos ni tipo destino para inferir - ln: 11
class A1 {
    static <T> Lista<T> crear()
    {
        return null;
    }

    void m1()
    {
        for (var x : crear()) { }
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

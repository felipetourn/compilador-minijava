// Foreach sobre el resultado de un metodo generico con informacion del argumento y sobre un ternario de iterables del mismo tipo, con tipo declarado y con var
class A1 {
    static <T> Lista<T> unitaria(T x)
    {
        return null;
    }

    void m1(boolean cond, Lista<String> a, Lista<String> b)
    {
        for (String s : unitaria("a")) { }
        for (var t : unitaria(new A1())) { }
        for (String s : cond ? a : b) { }
        for (var u : cond ? a : null) { }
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

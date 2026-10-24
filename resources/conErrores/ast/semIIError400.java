///[Error:?|6]
// Foreach sobre un ternario cuyas ramas iterables no tienen tipo comun - ln: 6
class A1 {
    void m1(boolean cond, Lista<String> a, Lista<Alfa> b)
    {
        for (var x : cond ? a : b) { }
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

class Alfa {
}

class Init{
    static void main()
    { }
}

///[Error:Lista|6]
// Foreach sobre un diamante sin informacion para inferir el parametro de tipo - ln: 6
class A1 {
    void m1()
    {
        for (var x : new Lista<>()) { }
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

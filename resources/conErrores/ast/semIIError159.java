///[Error:Coleccion|4]
// Parametro de una clase generica iterable sin argumento (Semantica 5.2: no hay tipos raw) - ln: 4
class A1 {
    void m1(Coleccion c)
    {
        for (String s : c) { }
    }
}

class Coleccion<E> implements MiniIterable<E> {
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

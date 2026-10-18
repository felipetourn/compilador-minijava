///[Error:s|6]
// Decision propia (como Java): una clase generica sin argumento se recorre como Object - ln: 6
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

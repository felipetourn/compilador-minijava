///[Error:int|6]
// Cuerpo del foreach que es una declaracion local sin bloque - ln: 6
class A1 {
    void m1(Lista l)
    {
        for (var s : l) int y = 1;
    }
}

class Lista implements MiniIterable<String> {
    void start() { }

    String next()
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

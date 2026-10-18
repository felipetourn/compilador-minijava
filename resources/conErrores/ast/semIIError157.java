///[Error:Z1|6]
// Foreach con un tipo declarado inexistente - ln: 6
class A1 {
    void m1(Lista l)
    {
        for (Z1 x : l) { }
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

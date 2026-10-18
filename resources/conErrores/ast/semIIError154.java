///[Error:x|6]
// La variable del foreach no puede redeclarar un parametro - ln: 6
class A1 {
    void m1(Lista l, int x)
    {
        for (String x : l) { }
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

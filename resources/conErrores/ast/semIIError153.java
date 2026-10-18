///[Error:x|7]
// La variable del foreach no es visible despues del for - ln: 7
class A1 {
    void m1(Lista l)
    {
        for (String x : l) { }
        x = null;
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

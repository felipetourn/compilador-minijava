///[Error:x|6]
// Foreach con tipo declarado incompatible con el tipo del elemento - ln: 6
class A1 {
    void m1(Lista l)
    {
        for (int x : l) { }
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

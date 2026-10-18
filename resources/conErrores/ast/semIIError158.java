///[Error:=|6]
// La variable var del foreach toma el tipo del elemento (String), asi que no acepta un int - ln: 6
class A1 {
    void m1(Lista l)
    {
        for (var s : l) s = 3;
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

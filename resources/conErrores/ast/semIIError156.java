///[Error:s|8]
// Redeclaracion en el cuerpo de la variable del foreach - ln: 8
class A1 {
    void m1(Lista l)
    {
        for (var s : l)
        {
            String s = null;
        }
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

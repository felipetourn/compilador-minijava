///[Error:f|17]
// Lambda cuyo destino es una interfaz sealed: no es funcional, como en Java - ln: 17
sealed interface Op permits Doble {
    int aplicar(int x);
}

final class Doble implements Op {
    public int aplicar(int x)
    {
        return x * 2;
    }
}

class Alfa {
    void m()
    {
        Op f = x -> x;
    }
}

class Init{
    static void main()
    { }
}

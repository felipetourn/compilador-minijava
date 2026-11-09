///[Error:->|13]
// Cuerpo de lambda que es una llamada void para un metodo funcional que devuelve int - ln: 13
interface Op {
    int aplicar(int x);
}

class Alfa {
    static void nada(int i)
    { }

    void m()
    {
        Op f = x -> Alfa.nada(x);
    }
}

class Init{
    static void main()
    { }
}

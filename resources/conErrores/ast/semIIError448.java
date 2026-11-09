///[Error:->|10]
// Lambda usada como receptor de una llamada: no tiene tipo destino - ln: 10
interface Op {
    int aplicar(int x);
}

class Alfa {
    void m()
    {
        int i = (x -> x).aplicar(1);
    }
}

class Init{
    static void main()
    { }
}

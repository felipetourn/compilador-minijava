///[Error:f|14]
// Lambda cuyo destino hereda el metodo funcional y declara otro: deja de ser funcional - ln: 14
interface Op {
    int aplicar(int x);
}

interface OpDoble extends Op {
    int otro(int y);
}

class Alfa {
    void m()
    {
        OpDoble f = x -> x;
    }
}

class Init{
    static void main()
    { }
}

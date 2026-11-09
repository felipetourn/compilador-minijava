///[Error:k|12]
// Acceso implicito a un atributo dentro de una lambda (equivale a this.k) - ln: 12
interface Op {
    int aplicar(int x);
}

class Alfa {
    int k;

    void m()
    {
        Op f = x -> x + k;
    }
}

class Init{
    static void main()
    { }
}

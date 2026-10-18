///[Error:->|10]
// Inicializacion de var con un ternario con rama lambda, no hay tipo destino - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1(boolean c)
    {
        var f = c ? x -> x : null;
    }
}

class Init{
    static void main()
    { }
}

///[Error:x|10]
// Parametro de lambda con el nombre de un parametro del metodo - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1(int x)
    {
        Op1 f = x -> 0;
    }
}

class Init{
    static void main()
    { }
}

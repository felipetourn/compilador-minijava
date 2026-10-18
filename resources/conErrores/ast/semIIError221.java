///[Error:f|10]
// Ternario con una rama lambda y otra lambda con cantidad de parametros incorrecta - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1(boolean c)
    {
        Op1 f = c ? x -> x : (a, b) -> a;
    }
}

class Init{
    static void main()
    { }
}

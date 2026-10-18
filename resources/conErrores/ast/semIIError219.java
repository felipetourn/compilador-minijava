///[Error:f|10]
// Lambda parentizada con cantidad de parametros incorrecta, reporta la declaracion - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        Op1 f = (() -> 1);
    }
}

class Init{
    static void main()
    { }
}

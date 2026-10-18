///[Error:->|10]
// Cuerpo de lambda que es una llamada void donde se espera int - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        Op1 f = x -> System.printIln(x);
    }
}

class Init{
    static void main()
    { }
}

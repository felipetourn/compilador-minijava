///[Error:fs|10]
// Lambda con tipo destino un arreglo de interfaces funcionales - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        Op1[] fs = x -> x;
    }
}

class Init{
    static void main()
    { }
}

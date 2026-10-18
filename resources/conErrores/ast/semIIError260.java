///[Error:Op1|10]
// Lambda con cantidad de parametros incorrecta en un inicializador de arreglo de interfaces funcionales - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        Op1[] fs = new Op1[]{ x -> x, (a, b) -> a };
    }
}

class Init{
    static void main()
    { }
}

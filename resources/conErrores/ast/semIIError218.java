///[Error:a|12]
// Lambda en un metodo estatico que usa un atributo - ln: 12
interface Op1 {
    int apply(int x);
}

class A1 {
    int a;

    static void m1()
    {
        Op1 f = x -> a;
    }
}

class Init{
    static void main()
    { }
}

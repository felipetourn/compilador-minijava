///[Error:a|9]
// Inicializacion de atributo con una lambda que usa un atributo sin receptor - ln: 9
interface Op1 {
    int apply(int x);
}

class A1 {
    int a;
    Op1 f = x -> a;
}

class Init{
    static void main()
    { }
}

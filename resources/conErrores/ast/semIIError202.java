///[Error:->|10]
// Cuerpo de lambda incorrecto en un return - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    Op1 m1()
    {
        return x -> true;
    }
}

class Init{
    static void main()
    { }
}

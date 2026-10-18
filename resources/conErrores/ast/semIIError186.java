///[Error:return|10]
// Lambda con cantidad de parametros incorrecta en un return - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    Op1 m1()
    {
        return () -> 1;
    }
}

class Init{
    static void main()
    { }
}

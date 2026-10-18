///[Error:return|10]
// Return de un ternario con rama lambda de cantidad de parametros incorrecta - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    Op1 m1(boolean c)
    {
        return c ? x -> x : (a, b) -> a;
    }
}

class Init{
    static void main()
    { }
}

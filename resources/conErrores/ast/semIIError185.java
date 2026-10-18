///[Error:f|10]
// Lambda con un parametro sin parentesis para un metodo con dos - ln: 10
interface Op2 {
    int apply(int a, int b);
}

class A1 {
    void m1()
    {
        Op2 f = x -> x;
    }
}

class Init{
    static void main()
    { }
}

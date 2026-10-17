///[Error:m2|11]
// El argumento boolean no conforma con el parametro int de un metodo estatico - ln: 11
class A1 {
    static int m2(int x)
    {
        return x;
    }

    void m1()
    {
        var y = A1.m2(true);
    }
}

class Init{
    static void main()
    { }
}

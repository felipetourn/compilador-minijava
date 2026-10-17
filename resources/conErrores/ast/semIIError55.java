///[Error:m2|11]
// El argumento boolean no conforma con el parametro int - ln: 11
class A1 {
    int m2(int x)
    {
        return x;
    }

    void m1()
    {
        var y = m2(true);
    }
}

class Init{
    static void main()
    { }
}

///[Error:n|6]
// El ternario tiene tipo String, que no conforma con int - ln: 6
class A1 {
    void m1(boolean b)
    {
        int n = b ? "a" : "b";
    }
}

class Init{
    static void main()
    { }
}

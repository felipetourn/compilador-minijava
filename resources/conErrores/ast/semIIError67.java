///[Error:I1|8]
// No se instancian interfaces - ln: 8
interface I1 { }

class A1 {
    void m1()
    {
        var x = new I1();
    }
}

class Init{
    static void main()
    { }
}

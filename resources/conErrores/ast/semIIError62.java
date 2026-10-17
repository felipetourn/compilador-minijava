///[Error:I1|8]
// Una llamada estatica debe nombrar una clase, no una interfaz - ln: 8
interface I1 { }

class A1 {
    void m1()
    {
        var x = I1.m2();
    }
}

class Init{
    static void main()
    { }
}

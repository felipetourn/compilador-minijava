///[Error:+|6]
// La concatenacion no admite objetos - ln: 6
class A1 {
    void m1()
    {
        String s = "a" + new A1();
    }
}

class Init{
    static void main()
    { }
}

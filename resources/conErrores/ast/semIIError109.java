///[Error:(|10]
// Una llamada parentizada no cuenta como sentencia de llamada - ln: 10
class A1 {
    void m2()
    {
    }

    void m1()
    {
        (m2());
    }
}

class Init{
    static void main()
    { }
}

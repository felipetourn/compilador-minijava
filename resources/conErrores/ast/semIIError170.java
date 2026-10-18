///[Error:->|6]
// Lambda parentizada como receptor de una llamada - ln: 6
class A1 {
    void m1()
    {
        (x -> x).toString();
    }
}

class Init{
    static void main()
    { }
}

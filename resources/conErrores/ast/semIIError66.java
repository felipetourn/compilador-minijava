///[Error:v|6]
// No se puede inferir el tipo de var desde una llamada estatica void (System.println) - ln: 6
class A1 {
    void m1()
    {
        var v = System.println();
    }
}

class Init{
    static void main()
    { }
}

///[Error:A1|8]
// Declaracion local de tipo clase como cuerpo directo de un else - ln: 8
class A1 {
    void m1()
    {
        if (true)
            ;
        else A1 a;
    }
}

class Init{
    static void main()
    { }
}

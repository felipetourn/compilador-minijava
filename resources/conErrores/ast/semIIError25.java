///[Error:c|6]
// El inicializador no puede referirse a la local que se declara y no hay atributo c - ln: 6
class A1 {
    void m1()
    {
        int c = c;
    }
}

class Init{
    static void main()
    { }
}

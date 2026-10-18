///[Error:=|12]
// Lambda con dos parametros para un metodo con uno, en una asignacion a un atributo - ln: 12
interface Op1 {
    int apply(int x);
}

class A1 {
    Op1 f;

    void m1()
    {
        f = (a, b) -> a;
    }
}

class Init{
    static void main()
    { }
}

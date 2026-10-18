///[Error:=|10]
// Lambda con cantidad de parametros incorrecta en la actualizacion de un for clasico - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        for (Op1 f = x -> x; ; f = () -> 1) { }
    }
}

class Init{
    static void main()
    { }
}

///[Error:Caja|14]
// Lambda con cantidad de parametros incorrecta como argumento de un constructor - ln: 14
interface Op1 {
    int apply(int x);
}

class Caja {
    Caja(Op1 f) { }
}

class A1 {
    void m1()
    {
        Caja c = new Caja((a, b) -> a);
    }
}

class Init{
    static void main()
    { }
}

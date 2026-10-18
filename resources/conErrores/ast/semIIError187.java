///[Error:usar|12]
// Lambda con cantidad de parametros incorrecta como argumento de un metodo propio - ln: 12
interface Op1 {
    int apply(int x);
}

class A1 {
    void usar(Op1 f) { }

    void m1()
    {
        usar((a, b) -> a);
    }
}

class Init{
    static void main()
    { }
}

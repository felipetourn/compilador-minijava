///[Error:->|14]
// Lambda anidada cuyo cuerpo no conforma con el retorno de la interfaz interna - ln: 14
interface Op1 {
    int apply(int x);
}

interface Curry {
    Op1 apply(int x);
}

class A1 {
    void m1()
    {
        Curry c = a -> b -> true;
    }
}

class Init{
    static void main()
    { }
}

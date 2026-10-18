///[Error:h|13]
// Lambda con cantidad de parametros incorrecta para una interfaz que hereda su unico metodo - ln: 13
interface Op1 {
    int apply(int x);
}

interface Hija extends Op1 {
}

class A1 {
    void m1()
    {
        Hija h = () -> 1;
    }
}

class Init{
    static void main()
    { }
}

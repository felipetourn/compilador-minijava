///[Error:->|10]
// Cuerpo de lambda para un metodo void que es una creacion parentizada - ln: 10
interface Accion {
    void ejecutar();
}

class A1 {
    void m1()
    {
        Accion a = () -> (new A1());
    }
}

class Init{
    static void main()
    { }
}

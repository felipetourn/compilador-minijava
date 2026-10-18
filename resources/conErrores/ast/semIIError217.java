///[Error:m2|12]
// Lambda con cuerpo void que llama a un metodo de instancia sin receptor - ln: 12
interface Accion {
    void ejecutar();
}

class A1 {
    void m2() { }

    void m1()
    {
        Accion acc = () -> m2();
    }
}

class Init{
    static void main()
    { }
}

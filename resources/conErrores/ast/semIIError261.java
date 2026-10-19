///[Error:Contenedor|10]
// Diamante sobre una interfaz - ln: 10
interface Contenedor<T> {
    T obtener();
}

class A1 {
    void m1()
    {
        Contenedor<String> c = new Contenedor<>();
    }
}

class Init{
    static void main()
    { }
}

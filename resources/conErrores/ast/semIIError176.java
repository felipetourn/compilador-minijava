///[Error:v|9]
// Lambda con tipo destino una interfaz sin metodos - ln: 9
interface Vacia {
}

class A1 {
    void m1()
    {
        Vacia v = () -> 1;
    }
}

class Init{
    static void main()
    { }
}

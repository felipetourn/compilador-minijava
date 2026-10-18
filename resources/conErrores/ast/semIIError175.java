///[Error:d|11]
// Lambda con tipo destino una interfaz con dos metodos - ln: 11
interface DosMetodos {
    int m1(int x);
    int m2(int x);
}

class A1 {
    void m1()
    {
        DosMetodos d = x -> x;
    }
}

class Init{
    static void main()
    { }
}

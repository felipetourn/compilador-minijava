///[Error:d|14]
// Lambda con tipo destino una interfaz que hereda un metodo y declara otro - ln: 14
interface Op1 {
    int apply(int x);
}

interface Doble extends Op1 {
    int otro(int y);
}

class A1 {
    void m1()
    {
        Doble d = x -> x;
    }
}

class Init{
    static void main()
    { }
}

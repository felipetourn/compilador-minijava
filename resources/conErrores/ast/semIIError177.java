///[Error:it|6]
// Lambda con tipo destino MiniIterable, que tiene tres metodos - ln: 6
class A1 {
    void m1()
    {
        MiniIterable<String> it = () -> null;
    }
}

class Init{
    static void main()
    { }
}

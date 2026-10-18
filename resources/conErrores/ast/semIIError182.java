///[Error:t|6]
// Lambda con tipo destino una variable de tipo - ln: 6
class Caja<T> {
    void m1()
    {
        T t = x -> x;
    }
}

class Init{
    static void main()
    { }
}

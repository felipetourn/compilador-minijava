///[Error:->|10]
// Lambda en una clase generica cuyo cuerpo no conforma con la variable de tipo - ln: 10
interface Fun<T> {
    T apply(T x);
}

class Caja<T> {
    void m1()
    {
        Fun<T> f = x -> 1;
    }
}

class Init{
    static void main()
    { }
}

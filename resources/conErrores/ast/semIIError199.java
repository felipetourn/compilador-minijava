///[Error:Fun|10]
// Variable local de un tipo generico sin argumento (Semantica 5.2: no hay tipos raw) - ln: 10
interface Fun<T> {
    T apply(T x);
}

class A1 {
    void m1()
    {
        Fun raw = o -> o;
    }
}

class Init{
    static void main()
    { }
}

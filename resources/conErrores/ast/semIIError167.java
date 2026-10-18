///[Error:->|6]
// Lambda como iterable de un foreach - ln: 6
class A1 {
    void m1()
    {
        for (var e : x -> x) { }
    }
}

class Init{
    static void main()
    { }
}

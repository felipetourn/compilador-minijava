///[Error:a|14]
// Lambda anidada con un parametro con el mismo nombre que el de la lambda externa - ln: 14
interface Op1 {
    int apply(int x);
}

interface Curry {
    Op1 apply(int x);
}

class A1 {
    void m1()
    {
        Curry c = a -> a -> 0;
    }
}

class Init{
    static void main()
    { }
}

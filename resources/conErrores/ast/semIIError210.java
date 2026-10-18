///[Error:a|14]
// Lambda anidada que usa el parametro de la lambda externa - ln: 14
interface Op1 {
    int apply(int x);
}

interface Curry {
    Op1 apply(int x);
}

class A1 {
    void m1()
    {
        Curry c = a -> b -> b + a;
    }
}

class Init{
    static void main()
    { }
}

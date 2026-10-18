///[Error:a|12]
// Lambda que asigna a un atributo sin receptor - ln: 12
interface Setter {
    void set(int[] a);
}

class A1 {
    int a;

    void m1()
    {
        Setter s = arr -> a = arr[0];
    }
}

class Init{
    static void main()
    { }
}

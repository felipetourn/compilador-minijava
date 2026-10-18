///[Error:n|11]
// Lambda que asigna a una variable local capturada - ln: 11
interface Setter {
    void set(int[] a);
}

class A1 {
    void m1()
    {
        int n = 0;
        Setter s = arr -> n = arr[0];
    }
}

class Init{
    static void main()
    { }
}

///[Error:=|6]
// Sin conversiones implicitas entre primitivos: int no conforma con char - ln: 6
class A1 {
    void m1(char c)
    {
        c = 1;
    }
}

class Init{
    static void main()
    { }
}

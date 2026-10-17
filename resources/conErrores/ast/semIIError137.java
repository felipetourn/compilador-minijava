///[Error:i|7]
// La variable declarada en el for no es visible despues del for - ln: 7
class A1 {
    void m1()
    {
        for (int i = 0; i < 3; i++) { }
        i = 5;
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}

///[Error:x|6]
// La promocion de char y float da float, que no se convierte a int - ln: 6
class A1 {
    void m1()
    {
        int x = 'a' + 1.5f;
    }
}

class Init{
    static void main()
    { }
}

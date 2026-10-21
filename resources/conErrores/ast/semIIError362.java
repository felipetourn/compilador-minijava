///[Error:c|6]
// Un int que no es constante no se convierte a char aunque se sume a un char - ln: 6
class A1 {
    void m1(int i)
    {
        char c = 'a' + i;
    }
}

class Init{
    static void main()
    { }
}

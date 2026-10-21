///[Error:=|6]
// Un int que no es constante no se convierte a char - ln: 6
class A1 {
    void m1(char c, int i)
    {
        c = i;
    }
}

class Init{
    static void main()
    { }
}

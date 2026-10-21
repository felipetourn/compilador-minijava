///[Error:c|6]
// Ternario con char y un int no constante: el tipo es int y no se convierte a char - ln: 6
class A1 {
    void m1(boolean b, int i)
    {
        char c = b ? 'a' : i;
    }
}

class Init{
    static void main()
    { }
}

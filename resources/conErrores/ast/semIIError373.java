///[Error:m2|10]
// En una invocacion no se convierte una constante int a char (solo en asignaciones) - ln: 10
class A1 {
    void m2(char c)
    {
    }

    void m1()
    {
        m2(65);
    }
}

class Init{
    static void main()
    { }
}

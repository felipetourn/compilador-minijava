///[Error:i|8]
// Redeclaracion en el cuerpo de la variable declarada en el for - ln: 8
class A1 {
    void m1()
    {
        for (int i = 0; i < 3; i++)
        {
            int i = 1;
        }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}

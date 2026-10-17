///[Error:m2|11]
// Un metodo de instancia no puede llamarse usando solo el nombre de la clase - ln: 11
class A1 {
    int m2()
    {
        return 1;
    }

    void m1()
    {
        var x = A1.m2();
    }
}

class Init{
    static void main()
    { }
}

///[Error:x|6][Error:b|8]
// Una declaracion clasica cuya inicializacion falla igual declara la variable: sus usos posteriores no se reportan como no declarados
class A1 {
    void m1()
    {
        int x = true;
        x = 1;
        boolean b = x;
        b = false;
    }
}

class Init{
    static void main()
    { }
}

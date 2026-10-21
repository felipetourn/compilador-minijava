///[Error:}|8]
// if/else donde solo una rama retorna: el metodo puede terminar sin retornar - ln: 8
class A1 {
    int m1(boolean b)
    {
        if (b) return 1;
        else b = false;
    }
}

class Init{
    static void main()
    { }
}

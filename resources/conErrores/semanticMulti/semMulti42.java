///[Error:int|7][Error:y|7][Error:}|14][Error:{|18][Error:m1|20]
// Todos los caminos: un solo inalcanzable por bloque y se siguen chequeando los tipos, falta de retorno, cuerpo de while(false) e inalcanzable despues de un for sin condicion
class A1 {
    int m1()
    {
        return 1;
        int y = true;
        return 2;
    }

    int m2(boolean b)
    {
        if (b) return 1;
    }

    void m3()
    {
        while (false) { m1(); }
        for (;;) { }
        m1();
    }
}

class Init{
    static void main()
    { }
}

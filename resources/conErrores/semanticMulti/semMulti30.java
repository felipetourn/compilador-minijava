///[Error:a|6][Error:b|6][Error:=|8]
// Cada declarador de una declaracion clasica se chequea por separado y los correctos quedan declarados
class A1 {
    void m1()
    {
        int a = true, b = "c", c = 3;
        c = 4;
        c = false;
    }
}

class Init{
    static void main()
    { }
}

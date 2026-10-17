///[Error:=|6]
// Crear un arreglo no designa un destino asignable - ln: 6
class A1 {
    void m1()
    {
        new int[3] = null;
    }
}

class Init{
    static void main()
    { }
}

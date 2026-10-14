///[Error:var|6][Error:int|8]
// Declaraciones locales como cuerpo directo del then y del else: se reportan las dos
class A1 {
    void m1()
    {
        if (true) var x = 1;
        else
            int y;
    }
}

class Init{
    static void main()
    { }
}

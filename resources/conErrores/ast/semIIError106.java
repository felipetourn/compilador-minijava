///[Error:crear|13]
// Una llamada intermedia no alcanza: el ultimo eslabon debe ser una llamada - ln: 13
class A1 {
    int x;

    A1 crear()
    {
        return this;
    }

    void m1()
    {
        crear().x;
    }
}

class Init{
    static void main()
    { }
}

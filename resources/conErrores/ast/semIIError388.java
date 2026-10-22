///[Error:identidad|11]
// Un metodo generico no puede inferir U desde un argumento primitivo: no hay boxing - ln: 11
class A1 {
    <U> U identidad(U x)
    {
        return x;
    }

    void m1()
    {
        float f = identidad(1.5f);
    }
}

class Init{
    static void main()
    { }
}

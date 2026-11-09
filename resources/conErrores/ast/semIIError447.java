///[Error:doble|15]
// Llamada implicita a un metodo de instancia dentro de una lambda (equivale a this.doble) - ln: 15
interface Op {
    int aplicar(int x);
}

class Alfa {
    int doble(int i)
    {
        return i * 2;
    }

    void m()
    {
        Op f = x -> doble(x);
    }
}

class Init{
    static void main()
    { }
}

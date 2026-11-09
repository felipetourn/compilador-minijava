///[Error:i|11]
// Parametro de la lambda con el nombre de la variable de un for clasico - ln: 11
interface Op {
    int aplicar(int x);
}

class Alfa {
    void m()
    {
        for (int i = 0; i < 2; i = i + 1) {
            Op f = i -> i;
        }
    }
}

class Init{
    static void main()
    { }
}

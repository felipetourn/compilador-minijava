///[Error:->|11]
// Interfaz con un metodo propio y toString es funcional, el cuerpo se chequea contra el metodo propio - ln: 11
interface ConTexto {
    int f(int x);
    String toString();
}

class A1 {
    void m1()
    {
        ConTexto c = x -> true;
    }
}

class Init{
    static void main()
    { }
}

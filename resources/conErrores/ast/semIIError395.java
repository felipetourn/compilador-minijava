///[Error:++|10]
// El cuerpo de una lambda void con parametro char no admite el postfijo - ln: 10
interface Accion {
    void ejecutar(char c);
}

class A1 {
    void m1()
    {
        Accion a = c -> c++;
    }
}

class Init{
    static void main()
    { }
}

///[Error:a|4][Error:c|5][Error:=|10][Error:d|15]
// Errores en inicializaciones de atributos y luego en metodos; los atributos heredados no se vuelven a chequear en la subclase
class A1 {
    int a = true;
    int b = c;
    int c = 1;

    void m1()
    {
        a = false;
    }
}

class B1 extends A1 {
    boolean d = a;
}

class Init{
    static void main()
    { }
}

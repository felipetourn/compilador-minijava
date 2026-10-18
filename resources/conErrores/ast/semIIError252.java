///[Error:->|8]
// Inicializacion de atributo con una lambda de cuerpo incompatible - ln: 8
interface Op1 {
    int apply(int x);
}

class A1 {
    Op1 f = x -> true;
}

class Init{
    static void main()
    { }
}

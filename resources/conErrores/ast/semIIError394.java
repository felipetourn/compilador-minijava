///[Error:secreto|14]
// Un atributo privado de otra clase no puede usarse en el cuerpo de una lambda - ln: 14
interface Funcion {
    int aplicar(Alfa a);
}

class Alfa {
    private int secreto;
}

class Beta {
    void m1()
    {
        Funcion f = a -> a.secreto;
    }
}

class Init{
    static void main()
    { }
}

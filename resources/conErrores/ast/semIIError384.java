///[Error:mostrar|10]
// Un metodo privado no puede redefinir un metodo publico heredado (reduce la visibilidad) - ln: 10
class Padre {
    void mostrar()
    {
    }
}

class Hija extends Padre {
    private void mostrar()
    {
    }
}

class Init{
    static void main()
    { }
}

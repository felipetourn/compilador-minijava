///[Error:int|14]
// Argumentos de tipo explicitos: un tipo primitivo no puede ser argumento de tipo (error sintactico) - ln: 14
class Aa {
    <T> T identidad(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    {
        var a = new Aa();
        a.<int>identidad(1);
    }
}

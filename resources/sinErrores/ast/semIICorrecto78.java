// Argumentos de tipo explicitos donde la inferencia no tiene informacion: metodo sin parametros llamado como sentencia y como inicializacion
class Aa {
    static <T> T fabricar()
    {
        return null;
    }
}

class Init{
    static void main()
    {
        Aa.<String>fabricar();
        var s = Aa.<String>fabricar();
        String t = s;
    }
}

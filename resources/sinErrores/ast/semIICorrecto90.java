// Inferencia de un metodo generico sin parametros solo por el destino: inicializacion, asignacion, return, elemento de arreglo, argumento de metodo no generico y atributo
class Alfa {
    String atributo = crear();

    static <T> T crear()
    {
        return null;
    }

    void usar(String s)
    { }

    String dar()
    {
        return crear();
    }

    void m()
    {
        String s = crear();
        Alfa a;
        a = crear();
        String[] arr = new String[1];
        arr[0] = crear();
        usar(crear());
    }
}

class Init{
    static void main()
    { }
}

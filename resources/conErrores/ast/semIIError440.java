///[Error:arreglo|11]
// Metodo generico que retorna T[]: el argumento fija String y el destino exige Alfa[] - ln: 11
class Alfa {
    <T> T[] arreglo(T x)
    {
        return null;
    }

    void n()
    {
        Alfa[] a = arreglo("a");
    }
}

class Init{
    static void main()
    { }
}

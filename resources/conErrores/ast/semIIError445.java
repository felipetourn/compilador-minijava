///[Error:s|11]
// Captura de la variable de un foreach dentro de una lambda - ln: 11
interface Proveedor<T> {
    T dar();
}

class Alfa {
    void m(MiniIterable<String> it)
    {
        for (String s : it) {
            Proveedor<String> p = () -> s;
        }
    }
}

class Init{
    static void main()
    { }
}

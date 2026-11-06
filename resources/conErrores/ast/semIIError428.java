///[Error:super|22]
// super dentro de una lambda (error sintactico) - ln: 22
interface Funcion<T> {
    T aplicar(T x);
}

interface Proveedor<T> {
    T dar();
}

interface Op {
    int aplicar(int x);
}

interface Accion {
    void ejecutar(int x);
}

class Caja {
    String texto()
    {
        Proveedor<String> p = () -> super.toString();
        return p.dar();
    }
}

class Init{
    static void main()
    { }
}

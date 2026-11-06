///[Error:obtener|29]
// Metodo generico cuyo unico argumento es una lambda, llamado como sentencia: sin destino no hay informacion para inferir - ln: 29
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

class Aa {
    static <T> T obtener(Proveedor<T> p)
    {
        return p.dar();
    }
}

class Init{
    static void main()
    {
        Aa.obtener(() -> "x");
    }
}

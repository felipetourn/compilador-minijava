///[Error:Caja|21]
// Diamante en un return: infiere a traves de la interfaz implementada y falla su argumento - ln: 21
interface Contenedor<T> {
    T obtener();
}

class Caja<T> implements Contenedor<T> {
    Caja(T x)
    {
    }

    T obtener()
    {
        return null;
    }
}

class A1 {
    Contenedor<String> m1()
    {
        return new Caja<>(5);
    }
}

class Init{
    static void main()
    { }
}

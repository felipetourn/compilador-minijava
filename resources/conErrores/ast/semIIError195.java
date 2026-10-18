///[Error:->|10]
// Cuerpo de lambda para un metodo void que no es una llamada, creacion, asignacion ni ++/-- - ln: 10
interface Accion {
    void ejecutar();
}

class A1 {
    void m1()
    {
        Accion a = () -> 5;
    }
}

class Init{
    static void main()
    { }
}

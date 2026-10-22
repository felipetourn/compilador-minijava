// Lambda de una interfaz void con parametro int: el postfijo es un cuerpo valido
interface Accion {
    void ejecutar(int n);
}

class A1 {
    void m1()
    {
        Accion a = n -> n++;
    }
}

class Init{
    static void main()
    { }
}

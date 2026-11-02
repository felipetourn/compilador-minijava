///9801&Array index out of bounds&exitosamente
// Error en ejecucion: indice igual a la longitud del arreglo; el programa imprime el error y termina
class Init{
    static void main()
    {
        var a = new int[3];
        a[2] = 9801;
        debugPrint(a[2]);
        debugPrint(a[3]);
        debugPrint(9999);
    }
}

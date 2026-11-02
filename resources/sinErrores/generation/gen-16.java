///9802&Array index out of bounds&exitosamente
// Error en ejecucion: indice negativo al guardar en un arreglo
class Init{
    static void main()
    {
        var a = new int[3];
        debugPrint(9802);
        var i = 0 - 1;
        a[i] = 5;
        debugPrint(9999);
    }
}

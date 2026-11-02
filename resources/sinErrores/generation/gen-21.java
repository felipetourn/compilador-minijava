///9805&Negative array size&exitosamente
// Error en ejecucion: tamanio negativo en la ultima de tres dimensiones
class Init{
    static void main()
    {
        debugPrint(9805);
        var n = 0 - 3;
        var a = new int[2][3][n];
        debugPrint(9999);
    }
}

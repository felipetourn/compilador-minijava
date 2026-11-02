///9806&Array index out of bounds&exitosamente
// Error en ejecucion: indice fuera de rango en la segunda dimension de un arreglo de dos dimensiones
class Init{
    static void main()
    {
        var m = new int[2][3];
        m[1][2] = 9806;
        debugPrint(m[1][2]);
        m[1][3] = 1;
        debugPrint(9999);
    }
}

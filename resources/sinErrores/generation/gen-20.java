///9804&Negative array size&exitosamente
// Error en ejecucion: tamanio negativo en la segunda dimension con la primera en cero; todos los tamanios se controlan antes de crear el arreglo
class Init{
    static void main()
    {
        debugPrint(9804);
        var n = 0 - 1;
        var a = new int[0][n];
        debugPrint(9999);
    }
}

///9811&9812&9813&9814&9816&9817&9818&9819&exitosamente
// Arreglos de dos dimensiones: creacion, carga y guardado de componentes, length de cada dimension, componentes en cero, filas distintas, alias de una fila, reemplazo de una fila y recorrido anidado
class Init{
    static void main()
    {
        var m = new int[2][3];
        m[1][2] = 9811;
        debugPrint(m[1][2]);
        debugPrint(m.length + 9810);
        debugPrint(m[1].length + 9810);
        debugPrint(m[0][1] + 9814);
        m[0][2] = 5;
        debugPrint(m[1][2] + m[0][2]);
        var fila = m[1];
        fila[0] = 9817;
        debugPrint(m[1][0]);
        m[0] = new int[5];
        debugPrint(m[0].length + 9813);
        var g = new int[3][4];
        var i = 0;
        while (i < g.length)
        {
            var j = 0;
            while (j < g[i].length)
            {
                g[i][j] = (i * 4) + j;
                j = j + 1;
            }
            i = i + 1;
        }
        var s = 0;
        i = 0;
        while (i < g.length)
        {
            var j = 0;
            while (j < g[i].length)
            {
                s = s + g[i][j];
                j = j + 1;
            }
            i = i + 1;
        }
        debugPrint(s + 9753);
    }
}

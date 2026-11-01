///6101&6202&6303&6404&6505&exitosamente
// Control de flujo: if con y sin else, else con bloque y variable local, while con contador e if anidado, y while que no entra nunca
class Init{
    static void main()
    {
        var a = 5;
        if (a > 3)
            debugPrint(6101);
        else
            debugPrint(9999);
        if (a < 3)
            debugPrint(9998);
        else
        {
            var b = 6202;
            debugPrint(b);
        }
        if (a == 5)
            debugPrint(6303);
        var i = 0;
        var s = 0;
        while (i < 4)
        {
            if (i == 2)
                s = s + 100;
            else
                s = s + 1;
            i = i + 1;
        }
        debugPrint(6404 + s - 103);
        var j = 10;
        while (j < 3)
            debugPrint(9997);
        if (a != 5)
            debugPrint(9996);
        debugPrint(6505);
    }
}

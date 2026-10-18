///[Error:Inexistente|6][Error:Caja|7][Error:T|8][Error:y|9][Error:x|12][Error:p|14][Error:z|18][Error:i|22][Error:int|23]
// Variables locales clasicas: tipo no declarado, tipo sin argumento, variable de tipo no declarada, inicializacion incompatible en una declaracion multiple, redeclaracion en un bloque interno, choque con un parametro, uso fuera de su bloque, variable del for fuera de su alcance y declaracion como cuerpo de un if
class A1 {
    void m1(int p)
    {
        Inexistente a;
        Caja c;
        T t;
        int x = 1, y = true, w;
        w = x + y;
        {
            int x;
        }
        boolean p;
        {
            int z = 1;
        }
        z = 2;
        for (int i = 0; i < 3; i = i + 1) {
            w = i;
        }
        i = 5;
        if (true) int k = 1;
    }
}

class Caja<T> {
}

class Init{
    static void main()
    { }
}

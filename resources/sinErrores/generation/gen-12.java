///-8101&truefalse&8202&8303&8204&8404&8505&exitosamente
// Operadores unarios (-, +, !) y postfijos (++, --) sobre locales, parametros, atributos y encadenados, como sentencia y dentro de una expresion
class Contador {
    int c;

    Contador()
    {
        c = 8399;
    }

    int incrementar(int p)
    {
        p++;
        c++;
        c++;
        return p + c;
    }
}

class Init{
    static void main()
    {
        var x = 8101;
        System.printIln(-x);
        var b = true;
        System.printB(!(!b));
        System.printBln(!b);
        var y = 8200;
        y++;
        y++;
        debugPrint(y++ + 0);
        debugPrint(y + 100);
        debugPrint(+y + 1);
        var k = new Contador();
        debugPrint(k.incrementar(2));
        k.c--;
        debugPrint(k.c + 105);
    }
}

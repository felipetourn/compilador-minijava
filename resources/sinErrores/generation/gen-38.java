///<0.0>&<-0.0>&<1.0>&<-1.0>&<0.1>&<-1.5>&<100.0>&<1234567.0>&<1.234568E7>&<0.001>&<1.0E-4>&<1.0E10>&<3.402823E38>&<1.175494E-38>&<1.401298E-45>&<123.456>&<2.5>&[1.5&<-2.5>&<-2.5>&exitosamente
// Logro Floats y Coercion (literales e impresion): ceros con signo, enteros, decimales que no son exactos en binario, el limite de la notacion decimal (7 digitos enteros y 0.001), notacion cientifica, el maximo, el minimo normal y el minimo subnormal, printFln y menos unario sobre literal, variable y doble negacion
class Init{
    static void mostrar(float f)
    {
        System.printS("<");
        System.printF(f);
        System.printSln(">");
    }

    static void main()
    {
        Init.mostrar(0.0f);
        Init.mostrar(-0.0f);
        Init.mostrar(1.0f);
        Init.mostrar(-1.0f);
        Init.mostrar(0.1f);
        Init.mostrar(-1.5f);
        Init.mostrar(100.0f);
        Init.mostrar(1234567.0f);
        Init.mostrar(12345678.0f);
        Init.mostrar(0.001f);
        Init.mostrar(0.0001f);
        Init.mostrar(1e10f);
        Init.mostrar(3.4028235e38f);
        Init.mostrar(1.17549435e-38f);
        Init.mostrar(1.4e-45f);
        Init.mostrar(123.456f);
        float f = 2.5f;
        Init.mostrar(f);
        System.printS("[");
        System.printFln(1.5f);
        f = -f;
        Init.mostrar(f);
        Init.mostrar(-(-f));
    }
}

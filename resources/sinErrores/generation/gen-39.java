///<0.3333333>&<-2.5>&[1.0E10&<1.5>&<-1.0E-4>&exitosamente
// Logro Floats y Coercion (double): los double se representan como float (el literal se redondea a float en compilacion), printD y printDln, menos unario sobre double, y float o int pasados a printD (coercion a double)
class Init{
    static void main()
    {
        double d = 0.33333333;
        System.printS("<");
        System.printD(d);
        System.printSln(">");
        System.printS("<");
        System.printD(-2.5);
        System.printSln(">");
        System.printS("[");
        System.printDln(1e10);
        System.printS("<");
        System.printD(1.5f);
        System.printSln(">");
        d = -0.0001;
        System.printS("<");
        System.printD(d);
        System.printSln(">");
    }
}

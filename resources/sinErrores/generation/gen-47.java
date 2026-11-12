///<a:true>&<b:true>&<c:false>&<d:String>&<e:hola>&<f:3000>&<g:>&exitosamente
// Literales String como objetos unicos creados en el heap al arrancar, como en Java: el mismo literal en dos lugares es el mismo objeto (==), una concatenacion crea un objeto nuevo, toString sobre un literal, y un literal evaluado 3000 veces en un ciclo sin agotar el heap
class Init {
    static String saludo()
    {
        return "hola";
    }

    static void mostrar(String etiqueta, String s)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printS(s);
        System.printSln(">");
    }

    static void mostrarB(String etiqueta, boolean b)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printB(b);
        System.printSln(">");
    }

    static void main()
    {
        Init.mostrarB("a", "hola" == "hola");
        Init.mostrarB("b", Init.saludo() == "hola");
        String h = "ho";
        Init.mostrarB("c", h + "la" == "hola");
        Init.mostrar("d", "hola".toString());
        Init.mostrar("e", Init.saludo());
        int i = 0;
        while (i < 3000) {
            System.printS("");
            i = i + 1;
        }
        System.printS("<f:");
        System.printI(i);
        System.printSln(">");
        Init.mostrar("g", "");
    }
}

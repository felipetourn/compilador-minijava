///[Error:{|4]
class Clase1{
    void arreglos(){
        var a = new int[3]{1,2};
        var b = new int{1};
        var c = new int[]{1,,2};
        var d = new int[];
    }
    void genericos(){
        Caja<> x;
        var y = new Caja<Lista<>>();
        Caja<T,U> z;
    }
    void lambdas(){
        var f = x -> { return 1; };
        var g = (a b) -> a;
        var h = -> 1;
    }
    void ternario(){
        var i = a ? b;
        var j = a : b;
        var k = a ? : b;
    }
    int valido;
}
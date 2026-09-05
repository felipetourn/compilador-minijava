///[SinErrores]
interface Comparable{
    int comparar(Comparable o);
}
class Caja<T> implements Comparable{
    T contenido;
    T[] muchos;
    public Caja(T x){ }
    int comparar(Comparable o){
        return this.contenido.dato[0].metodo().otro;
    }
    static void m(){
        var a = new int[3][4];
        var b = new Caja<T>(null);
        var c = new Persona[2];
        while(true) { }
        if(a) if(b) ; else ;
    }
}
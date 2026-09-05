interface Comparable {
    public int comparar(Comparable otro);
}

class Producto implements Comparable {
    public String nombre;
    public double precio;
    public float descuento;
    public int stock;
    public char inicial;
    public boolean disponible;

    public void inicializar(String n, double p) {
        this.nombre = n;
        this.precio = p;
        this.descuento = 0.15f;
        this.stock = 0;
        this.inicial = '\u0050';
        this.disponible = false;
    }

    public int comparar(Comparable otro) {
        if (this.precio >= 100.0) {
            return 1;
        } else {
            return -1;
        }
    }

    /* Repone stock hasta alcanzar la cantidad pedida */
    public void reponer(int cantidad) {
        var i = 0;
        while (i < cantidad && i <= 999999999) {
            this.stock++;
            i++;
        }
        this.disponible = true;
    }

    public void etiquetar() {
        var texto = "Producto: \u00d1and\u00fa";
        var tabulador = '\t';
        var comilla = '\'';
        var total = this.precio * (1 - this.descuento);
        var promedio = total / 2;
        var resto = this.stock % 3;
        var iguales = this.stock == 0;
        var distintos = this.stock != 0;
        var nulo = null;   // referencia vacia
        var nuevo = new Producto();
        var caro = this.precio >= 100.0 ? true : false;
        var doble = x -> x * 2;
        var suma = (a, b) -> a + b;
        var cero = () -> 0;
        var previo = this.stock--;
        var resta = this.stock - -1;
    }

    private double aplicarDescuento(double base) {
        for (var k = 0; k < this.stock; k++) {
            base = base - base * this.descuento;
        }
        return base;
    }

    private void contar(int limite) {
        var j = 0;
        for (var n = 0; n <= limite; n++) {
            j++;
        }
    }
}

//#interface,1
//#Comparable,1
//#{,1
//#public,2
//#int,2
//#comparar,2
//#(,2
//#Comparable,2
//#otro,2
//#),2
//#;,2
//#},3
//#class,5
//#Producto,5
//#implements,5
//#Comparable,5
//#{,5
//#public,6
//#String,6
//#nombre,6
//#;,6
//#public,7
//#double,7
//#precio,7
//#;,7
//#public,8
//#float,8
//#descuento,8
//#;,8
//#public,9
//#int,9
//#stock,9
//#;,9
//#public,10
//#char,10
//#inicial,10
//#;,10
//#public,11
//#boolean,11
//#disponible,11
//#;,11
//#public,13
//#void,13
//#inicializar,13
//#(,13
//#String,13
//#n,13
//#,,13
//#double,13
//#p,13
//#),13
//#{,13
//#this,14
//#.,14
//#nombre,14
//#=,14
//#n,14
//#;,14
//#this,15
//#.,15
//#precio,15
//#=,15
//#p,15
//#;,15
//#this,16
//#.,16
//#descuento,16
//#=,16
//#0.15f,16
//#;,16
//#this,17
//#.,17
//#stock,17
//#=,17
//#0,17
//#;,17
//#this,18
//#.,18
//#inicial,18
//#=,18
//#'\u0050',18
//#;,18
//#this,19
//#.,19
//#disponible,19
//#=,19
//#false,19
//#;,19
//#},20
//#public,22
//#int,22
//#comparar,22
//#(,22
//#Comparable,22
//#otro,22
//#),22
//#{,22
//#if,23
//#(,23
//#this,23
//#.,23
//#precio,23
//#>=,23
//#100.0,23
//#),23
//#{,23
//#return,24
//#1,24
//#;,24
//#},25
//#else,25
//#{,25
//#return,26
//#-,26
//#1,26
//#;,26
//#},27
//#},28
//#public,31
//#void,31
//#reponer,31
//#(,31
//#int,31
//#cantidad,31
//#),31
//#{,31
//#var,32
//#i,32
//#=,32
//#0,32
//#;,32
//#while,33
//#(,33
//#i,33
//#<,33
//#cantidad,33
//#&&,33
//#i,33
//#<=,33
//#999999999,33
//#),33
//#{,33
//#this,34
//#.,34
//#stock,34
//#++,34
//#;,34
//#i,35
//#++,35
//#;,35
//#},36
//#this,37
//#.,37
//#disponible,37
//#=,37
//#true,37
//#;,37
//#},38
//#public,40
//#void,40
//#etiquetar,40
//#(,40
//#),40
//#{,40
//#var,41
//#texto,41
//#=,41
//#"Producto: \u00d1and\u00fa",41
//#;,41
//#var,42
//#tabulador,42
//#=,42
//#'\t',42
//#;,42
//#var,43
//#comilla,43
//#=,43
//#'\'',43
//#;,43
//#var,44
//#total,44
//#=,44
//#this,44
//#.,44
//#precio,44
//#*,44
//#(,44
//#1,44
//#-,44
//#this,44
//#.,44
//#descuento,44
//#),44
//#;,44
//#var,45
//#promedio,45
//#=,45
//#total,45
//#/,45
//#2,45
//#;,45
//#var,46
//#resto,46
//#=,46
//#this,46
//#.,46
//#stock,46
//#%,46
//#3,46
//#;,46
//#var,47
//#iguales,47
//#=,47
//#this,47
//#.,47
//#stock,47
//#==,47
//#0,47
//#;,47
//#var,48
//#distintos,48
//#=,48
//#this,48
//#.,48
//#stock,48
//#!=,48
//#0,48
//#;,48
//#var,49
//#nulo,49
//#=,49
//#null,49
//#;,49
//#var,50
//#nuevo,50
//#=,50
//#new,50
//#Producto,50
//#(,50
//#),50
//#;,50
//#var,51
//#caro,51
//#=,51
//#this,51
//#.,51
//#precio,51
//#>=,51
//#100.0,51
//#?,51
//#true,51
//#:,51
//#false,51
//#;,51
//#var,52
//#doble,52
//#=,52
//#x,52
//#->,52
//#x,52
//#*,52
//#2,52
//#;,52
//#var,53
//#suma,53
//#=,53
//#(,53
//#a,53
//#,,53
//#b,53
//#),53
//#->,53
//#a,53
//#+,53
//#b,53
//#;,53
//#var,54
//#cero,54
//#=,54
//#(,54
//#),54
//#->,54
//#0,54
//#;,54
//#var,55
//#previo,55
//#=,55
//#this,55
//#.,55
//#stock,55
//#--,55
//#;,55
//#var,56
//#resta,56
//#=,56
//#this,56
//#.,56
//#stock,56
//#-,56
//#-,56
//#1,56
//#;,56
//#},57
//#private,59
//#double,59
//#aplicarDescuento,59
//#(,59
//#double,59
//#base,59
//#),59
//#{,59
//#for,60
//#(,60
//#var,60
//#k,60
//#=,60
//#0,60
//#;,60
//#k,60
//#<,60
//#this,60
//#.,60
//#stock,60
//#;,60
//#k,60
//#++,60
//#),60
//#{,60
//#base,61
//#=,61
//#base,61
//#-,61
//#base,61
//#*,61
//#this,61
//#.,61
//#descuento,61
//#;,61
//#},62
//#return,63
//#base,63
//#;,63
//#},64
//#private,66
//#void,66
//#contar,66
//#(,66
//#int,66
//#limite,66
//#),66
//#{,66
//#var,67
//#j,67
//#=,67
//#0,67
//#;,67
//#for,68
//#(,68
//#var,68
//#n,68
//#=,68
//#0,68
//#;,68
//#n,68
//#<=,68
//#limite,68
//#;,68
//#n,68
//#++,68
//#),68
//#{,68
//#j,69
//#++,69
//#;,69
//#},70
//#},71
//#},72
//#$,451
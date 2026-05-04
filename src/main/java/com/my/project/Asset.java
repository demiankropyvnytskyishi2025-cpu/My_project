package com.my.project;

public abstract class Asset implements Comparable<Asset> {

    private String _name;

    private int _productivity;

    private int _money_need;
    Upgrader upgrader;


    public int compareTo(Asset o) {
        double myEff = (double) this._productivity / this._money_need;
        double otherEff = (double) o._productivity / o._money_need;

        int result = Double.compare(otherEff, myEff);

        if (result == 0) {
            return this._name.compareTo(o._name);
        }
        return result;
    }
    abstract boolean can_be_added(Dep_Changer dep);

    abstract boolean can_be_removed(Dep_Changer dep);

    public void set_name(String name) {_name = name;}
    public void set_upgrader(Upgrader upgrader){this.upgrader=upgrader;}
    public String get_name(){return _name;}
    public void upgrade() {
        if (upgrader != null) {
            upgrader.upgrade(this);
        }
    }
    public void set_productivity(int x){_productivity=x;}

    public int get_productivity(){return _productivity;}

    public void set_money_need(int x){_money_need=x;}

    public int get_money_need(){return _money_need;}

    public abstract String toString() ;
}

package com.my.project;

public class Asset_Worker extends Asset {

    public boolean can_be_removed(Dep_Changer dep){
        return (dep.count(Asset_Worker.class) - 1) >= dep.count(Asset_Machine.class);
    }

    public  boolean can_be_added(Dep_Changer dep){
        return true;
    }

    public Asset_Worker(Builder builder){
        set_name(builder._name);
        set_money_need(builder._money_need);
        set_productivity(builder._productivity);
    }

    public static class Builder{
        private String _name;
        private int _productivity;
        private int _money_need;

        public void set_money_need(int _money_need) {
            this._money_need = _money_need;
        }

        public void set_name(String _name) {
            this._name = _name;
        }

        public void set_productivity(int _productivity) {
            this._productivity = _productivity;
        }

        public Asset_Worker build(){
            if (_name == null||_name.isEmpty()) throw new IllegalStateException("Title is mandatory");
            if(_money_need<0||_productivity<0) throw new IllegalStateException("Stats must be positive");
            return new Asset_Worker(this);
        }

    }
    public String toString() {
        return String.format("Worker  || Name:  %-12s || Prod: %3d || Money_Spent: %5d$", get_name(), get_productivity(),get_money_need());
    }
}

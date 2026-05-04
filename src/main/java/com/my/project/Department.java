package com.my.project;

public class Department implements Dep_Changer, Dep_reader {
    public Linked_List<Asset> get_ls_safe(){
        return units;
    }
    public Linked_List<Asset> get_ls(){
        return units;
    }
    private String _name;

    private int _productivity_needs;

    private  int _profit;

    private Linked_List<Asset> units = new Linked_List();

    public Department(Builder builder){
        _name= builder._name;
        _productivity_needs= builder.productivity_needs;
        _profit= builder.profit;
    }


    public static class Builder{
        private String _name;
        private int productivity_needs;
        private int profit;

        public void set_profit(int profit) {
            this.profit = profit;
        }

        public void set_name(String _name) {
            this._name = _name;
        }

        public void set_productivity_needs(int productivity_needs) {
            this.productivity_needs = productivity_needs;
        }

        public Department build(){
            if (_name == null||_name.isEmpty()) throw new IllegalStateException("Title is mandatory");
            if(profit<0||productivity_needs<0) throw new IllegalStateException("Stats must be positive");
            return new Department(this);
        }

    }

    public String get_name() {return _name;}

    public void set_productivity_needs(int productivity_needs) {if(productivity_needs>0)_productivity_needs = productivity_needs;}

    public int get_productivity_needs() {return _productivity_needs;}

    public void set_profit(int profit) {if(profit>0)_profit = profit;}

    public int get_profit() {return _profit;}
}


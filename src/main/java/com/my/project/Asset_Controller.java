package com.my.project;
import org.springframework.stereotype.Service;
@Service
public class Asset_Controller implements Factory {
    Man_read reader;
    AssetRepository assetRepository;
    public Asset_Controller(Man_read reader, AssetRepository assetRepository){
        this.reader=  reader;
        this.assetRepository = assetRepository;
    }

    public boolean add_unit(String depa, int type, Data data){

        Dep_Changer dep = reader.search(depa);

        if(dep ==null)return false;
        Asset a = null;
        if(type==1){
            Asset_Worker.Builder builder =new Asset_Worker.Builder();
            builder.set_name(data.name());
            builder.set_productivity(data.prod());
            builder.set_money_need(data.money());
            a=builder.build();
            Upgrader u= new Upgrader() { public void upgrade(Asset asset) {
                asset.set_money_need((int) (asset.get_money_need()*1.2));
                asset.set_productivity((int) (asset.get_productivity()*1.4));
            } };
            a.set_upgrader(u);


        } else if (type==2) {
            Asset_Machine.Builder builder =new Asset_Machine.Builder();
            builder.set_name(data.name());
            builder.set_productivity(data.prod());
            builder.set_money_need(data.money());
            a=builder.build();

            a.set_upgrader(asset->{
                asset.set_money_need((int) (asset.get_money_need()*1.05));
                asset.set_productivity((int) (asset.get_productivity()*1.2));
            });
        }
        assert a != null;
        if(a.can_be_added(dep)){
            dep.get_ls().add(a);
            return assetRepository.save(depa, type == 1 ? "WORKER" : "MACHINE", data);
        }
        return false;

    }

    public boolean upgrade_unit(String depa,int index){
        Dep_Changer dep=reader.search(depa);
        if(dep==null){
            return false;
        }
        if (index < 0 || index >= dep.count(Asset.class)) {
            return false;
        }
        Asset unit = dep.get_ls().get(index);
        unit.upgrade();
        return assetRepository.updateStats(depa, index, unit.get_productivity(), unit.get_money_need());
    }

    public boolean move_unit(String sourceName, int index, String destName) {
        Dep_Changer source = reader.search(sourceName);
        Dep_Changer dest = reader.search(destName);


        if (source == null || dest == null) {
            return false;
        }


        if (index < 0 || index >= source.count(Asset.class)) {
            return false;
        }

        Asset unit = source.get_ls().get(index);


        if (unit.can_be_added(dest) &&
                (unit.can_be_removed(source))) {

            if (!assetRepository.moveToDepartment(sourceName, index, destName)) {
                return false;
            }
            source.get_ls().remove(index);
            dest.get_ls().add(unit);
            return true;
        }

        return false;
    }

    public boolean remove_unit(String depa,int index){
        Dep_Changer dep=reader.search(depa);
        if(dep==null){
            return false;
        }
        if(index<0||index>=dep.count(Asset.class)){
            return false;
        }
        if(dep.get_ls().get(index).can_be_removed(dep)){
            if (!assetRepository.deleteByDepartmentIndex(depa, index)) {
                return false;
            }
            dep.get_ls().remove(index);
            return true;
        }
        return false;

    }

}

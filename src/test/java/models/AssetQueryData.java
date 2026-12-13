package models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetQueryData {

    private GroupedAsset asset;

    public GroupedAsset getAsset() {
        return asset;
    }

    public void setAsset(GroupedAsset asset) {
        this.asset = asset;
    }
}
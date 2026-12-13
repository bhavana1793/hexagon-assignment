package models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SharedGroupedAssetData {

    private SharedGroupedAsset sharedGroupedAsset;

    public SharedGroupedAsset getSharedGroupedAsset() {
        return sharedGroupedAsset;
    }

    public void setSharedGroupedAsset(SharedGroupedAsset sharedGroupedAsset) {
        this.sharedGroupedAsset = sharedGroupedAsset;
    }
}
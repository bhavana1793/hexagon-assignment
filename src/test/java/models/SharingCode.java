package models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SharingCode {

    private String sharingCodeId;
    private String expireAt;

    public String getSharingCodeId() {
        return sharingCodeId;
    }

    public void setSharingCodeId(String sharingCodeId) {
        this.sharingCodeId = sharingCodeId;
    }

    public String getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(String expireAt) {
        this.expireAt = expireAt;
    }
}
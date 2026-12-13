package models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GroupedAsset {

    @JsonProperty("__typename")
    private String typename;

    private String id;
    private String message;
    private List<MeasurementAnnotation> measurementAnnotations;
    private List<SharingCode> sharingCodes;

    public String getTypename() {
        return typename;
    }

    public void setTypename(String typename) {
        this.typename = typename;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<MeasurementAnnotation> getMeasurementAnnotations() {
        return measurementAnnotations;
    }

    public void setMeasurementAnnotations(List<MeasurementAnnotation> measurementAnnotations) {
        this.measurementAnnotations = measurementAnnotations;
    }

    public List<SharingCode> getSharingCodes() {
        return sharingCodes;
    }

    public void setSharingCodes(List<SharingCode> sharingCodes) {
        this.sharingCodes = sharingCodes;
    }
}
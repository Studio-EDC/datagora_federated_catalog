package org.eclipse.edc.datagora.catalog.model;

import java.util.ArrayList;
import java.util.List;

public class DatagoraTargetNodeResponse {
    private int total;
    private List<DatagoraTargetNodeEntry> items = new ArrayList<>();

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public List<DatagoraTargetNodeEntry> getItems() {
        return items;
    }

    public void setItems(List<DatagoraTargetNodeEntry> items) {
        this.items = items;
    }
}

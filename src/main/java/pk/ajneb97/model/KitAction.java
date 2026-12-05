package pk.ajneb97.model;

import pk.ajneb97.model.item.KitItem;

import java.util.Locale;

public class KitAction {
    private String action;
    private KitItem displayItem;
    private boolean executeBeforeItems;
    private boolean countAsItem;
    private String errorType;

    public KitAction(String action, KitItem displayItem, boolean executeBeforeItems, boolean countAsItem) {
        this.action = action;
        this.displayItem = displayItem;
        this.executeBeforeItems = executeBeforeItems;
        this.countAsItem = countAsItem;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public KitItem getDisplayItem() {
        return displayItem;
    }

    public void setDisplayItem(KitItem displayItem) {
        this.displayItem = displayItem;
    }

    public boolean isExecuteBeforeItems() {
        return executeBeforeItems;
    }

    public void setExecuteBeforeItems(boolean executeBeforeItems) {
        this.executeBeforeItems = executeBeforeItems;
    }

    public boolean isCountAsItem() {
        return countAsItem;
    }

    public void setCountAsItem(boolean countAsItem) {
        this.countAsItem = countAsItem;
    }

    public String getErrorType() {
        return errorType;
    }

    public void setErrorType(String errorType) {
        this.errorType = errorType == null || errorType.isBlank() ? null : errorType.toLowerCase(Locale.ROOT);
    }

    public boolean matchesErrorType(String type) {
        return errorType == null || errorType.equals(type);
    }

    public KitAction copy(){
        KitItem item = displayItem != null ? displayItem.copy() : null;
        KitAction copy = new KitAction(action,item,executeBeforeItems,countAsItem);
        copy.setErrorType(errorType);
        return copy;
    }
}

package pk.ajneb97.model.item;

import java.util.ArrayList;
import java.util.List;

public record KitItemBannerData(List<String> patterns, String baseColor) {
    public KitItemBannerData {
        patterns = patterns == null ? new ArrayList<>() : new ArrayList<>(patterns);
    }

    public KitItemBannerData copy(){
        return new KitItemBannerData(patterns,baseColor);
    }
}

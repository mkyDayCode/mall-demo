package com.mky.scsx.utils;

import com.mky.scsx.pojo.Hot;
import org.springframework.util.StringUtils;

@SuppressWarnings({"all"})
public class HotOptions {

    public static boolean testHotInputLegal(Hot hot) {
        if (hot.getHotPrice() <= 0) {
            return false;
        }
        if (StringUtils.isEmpty(hot.getHotName())) {
            return false;
        }
        if (StringUtils.isEmpty(hot.getHotImageName())) {
            return false;
        }
        if (StringUtils.isEmpty(hot.getHotDescription())) {
            return false;
        }

        return true;
    }

    public static Hot updateHot(
            Integer hotId,
            String hotImageName,
            String hotName,
            String hotDescription,
            double hotPrice) {
        Hot hot = new Hot();
        hot.setHotId(hotId);
        hot.setHotName(hotName);
        hot.setHotImageName(hotImageName);
        hot.setHotDescription(hotDescription);
        hot.setHotPrice(hotPrice);
        return hot;
    }
}

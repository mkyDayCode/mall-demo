package com.mky.scsx.utils;

import org.springframework.util.StringUtils;

@SuppressWarnings({"all"})
public class CommentOptions {

    public static boolean testCommentInputLegal(
            String commentMsg,
            String commentUsername,
            double ratingScore
    ) {
        if (StringUtils.isEmpty(commentMsg)) {
            return false;
        }
        if (StringUtils.isEmpty(commentUsername)) {
            return false;
        }
        if (ratingScore < 0) {
            return false;
        }

        return true;
    }
}

package com.mky.scsx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mky.scsx.pojo.Comment;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;

public interface CommentService extends IService<Comment> {
    ResponseMessage findCommentByCommentId(Integer commentId);

    ResponseMessage findComments(PageData pageData);

    ResponseMessage addComment(Comment comment);

    ResponseMessage updateComment(Comment comment);

    ResponseMessage disabledComment(Integer commentId);

    ResponseMessage deleteComment(Integer commentId);

    ResponseMessage blackCommentList(PageData pageData);

    ResponseMessage enableComment(Integer commentId);
}

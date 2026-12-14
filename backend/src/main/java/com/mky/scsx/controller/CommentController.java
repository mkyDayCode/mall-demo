package com.mky.scsx.controller;

import com.mky.scsx.pojo.Comment;
import com.mky.scsx.service.CommentService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/comment")
public class CommentController {
    @Resource
    private CommentService commentService;

    @GetMapping("/findCommentByCommentId/{commentId}")
    public ResponseMessage findCommentByCommentId(@PathVariable("commentId") Integer commentId) {
        return commentService.findCommentByCommentId(commentId);
    }

    @GetMapping("/findComments")
    public ResponseMessage findComments(PageData pageData) {
        return commentService.findComments(pageData);
    }

    @PostMapping("/addComment")
    public ResponseMessage addComment(@RequestBody Comment comment) {
        return commentService.addComment(comment);
    }

    @PutMapping("/updateComment")
    public ResponseMessage updateComment(@RequestBody Comment comment) {
        return commentService.updateComment(comment);
    }

    // 逻辑删除评论
    @DeleteMapping("/disabledComment/{commentId}")
    public ResponseMessage disabledComment(@PathVariable("commentId") Integer commentId) {
        return commentService.disabledComment(commentId);
    }

    // 删除评
    @DeleteMapping("/deleteComment/{commentId}")
    public ResponseMessage deleteComment(@PathVariable("commentId") Integer commentId) {
        return commentService.deleteComment(commentId);
    }

    @GetMapping("/blackCommentList")
    public ResponseMessage blackCommentList(PageData pageData) {
        return commentService.blackCommentList(pageData);
    }

    @GetMapping("/enableComment/{commentId}")
    public ResponseMessage enableComment(@PathVariable("commentId") Integer commentId) {
        return commentService.enableComment(commentId);
    }

}

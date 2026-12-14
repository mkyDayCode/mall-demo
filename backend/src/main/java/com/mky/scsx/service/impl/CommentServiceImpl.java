package com.mky.scsx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mky.scsx.mapper.CommentMapper;
import com.mky.scsx.pojo.Comment;
import com.mky.scsx.service.CommentService;
import com.mky.scsx.utils.CommentOptions;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.Objects;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Resource
    private CommentMapper commentMapper;

    @Override
    public ResponseMessage findCommentByCommentId(Integer commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (Objects.isNull(comment)) {
            return new ResponseMessage(500, "评论不存在");
        }

        return new ResponseMessage(200, "查询成功", comment);
    }

    @Override
    public ResponseMessage findComments(PageData pageData) {
        Integer page = pageData.getPage();
        Integer size = pageData.getSize();
        String param = pageData.getParam();

        Page<Comment> pageInfo = new Page<>(page, size);
        Page<Comment> comments = commentMapper.findComments(pageInfo, param);

        return new ResponseMessage(200, "评论列表", comments);
    }

    @Override
    public ResponseMessage addComment(Comment comment) {
        String commentMsg = comment.getCommentMsg();
        String commentUsername = comment.getCommentUsername();
        double ratingScore = comment.getRatingScore();

        if (!CommentOptions.testCommentInputLegal(commentMsg, commentUsername, ratingScore)) {
            return new ResponseMessage(500, "评论信息输入不合法");
        }

        try {
            commentMapper.insertComment(commentMsg, commentUsername, ratingScore);
            return new ResponseMessage(200, "增加评论成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "增加评论失败");
        }
    }

    @Override
    public ResponseMessage updateComment(Comment comment) {
        Integer commentId = comment.getCommentId();
        String commentMsg = comment.getCommentMsg();
        String commentUsername = comment.getCommentUsername();
        double ratingScore = comment.getRatingScore();

        if (!CommentOptions.testCommentInputLegal(commentMsg, commentUsername, ratingScore)) {
            return new ResponseMessage(500, "评论信息输入不合法");
        }

        Comment findComment = commentMapper.selectById(commentId);
        if (Objects.isNull(findComment)) {
            return new ResponseMessage(500, "评论不存在");
        }

        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("comment_id", commentId);

        try {
            commentMapper.update(comment, queryWrapper);
            return new ResponseMessage(200, "更新评论成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "更新评论失败");
        }
    }

    @Override
    public ResponseMessage disabledComment(Integer commentId) {
        try {
            commentMapper.deleteById(commentId);
            return new ResponseMessage(200, "禁用评论成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "禁用评论失败");
        }
    }

    @Override
    public ResponseMessage deleteComment(Integer commentId) {
        try {
            commentMapper.deleteComment(commentId);
            return new ResponseMessage(200, "删除评论成功");
        } catch (Exception e) {
            return new ResponseMessage(500, "删除评论失败");
        }
    }

    @Override
    public ResponseMessage blackCommentList(PageData pageData) {
        Integer page = pageData.getPage();
        Integer size = pageData.getSize();
        String param = pageData.getParam();

        Page<Comment> pageInfo = new Page<>(page, size);
        Page<Comment> comments = commentMapper.blackCommentList(pageInfo, param);
        return new ResponseMessage(200, "黑名单评论列表", comments);
    }

    @Override
    public ResponseMessage enableComment(Integer commentId) {
        try {
            commentMapper.enableComment(commentId);
            return new ResponseMessage(200, "启用评论成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "启用评论失败");
        }
    }
}

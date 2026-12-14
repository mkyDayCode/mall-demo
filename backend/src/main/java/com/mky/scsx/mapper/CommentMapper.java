package com.mky.scsx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mky.scsx.pojo.Comment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;

public interface CommentMapper extends BaseMapper<Comment> {
    Page<Comment> findComments(Page<Comment> pageInfo, String param);

    @Insert("insert into comment values (null, #{commentUsername}, #{commentMsg}, #{ratingScore}, now(), 0)")
    void insertComment(String commentMsg, String commentUsername, double ratingScore);

    @Delete("delete from comment where comment_id = #{commentId}")
    void deleteComment(Integer commentId);

    Page<Comment> blackCommentList(Page<Comment> pageInfo, String param);

    @Update("update comment set comment_state = 0 where comment_id = #{commentId}")
    void enableComment(Integer commentId);
}

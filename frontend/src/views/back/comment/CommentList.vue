<template>
  <div>
    <!--    搜索框-->
    <center>
      <el-form :inline="true" :model="pageData" class="demo-form-inline">
        <el-form-item label="搜索评论">
          <el-input v-model="pageData.param" placeholder="请输入查询用户名"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="selectComment" icon="el-icon-search"></el-button>
        </el-form-item>
      </el-form>
    </center>
    <!--    新增商品按钮-->
    <el-button type="primary" @click="dialogFormVisibleAdd = true">新增评论</el-button>
    <!--    表格-->
    <el-table
      :data="tableData"
      border
      style="width: 100%">
      <!--      获取序号-->
      <el-table-column
        type="index"
        label="序号"
        width="60"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="commentId"
        label="ID"
        width="60"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="commentUsername"
        label="评论用户名"
        width="200"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="commentMsg"
        label="评论内容"
        width="200"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="ratingScore"
        label="评分"
        align="center"
        width="100">
      </el-table-column>
      <el-table-column
        prop="createTime"
        label="创建时间"
        align="center"
        width="200">
      </el-table-column>
      <el-table-column
        prop="commentState"
        label="状态"
        align="center"
        width="200">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.commentState"
            active-color="#13ce66"
            inactive-color="#ff4949"
            :active-value=0
            :inactive-value=1
            @change="disabledComment(scope.row.commentId)">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column
        label="操作"
        align="center">
        <template slot-scope="scope">
          <el-button @click="deleteComment(scope.row.commentId)" type="danger" size="small" icon="el-icon-delete"></el-button>
          <el-button  @click="openUpdateWindow(scope.row.commentId, scope.row.commentUsername, scope.row.commentMsg, scope.row.ratingScore)" type="primary" size="small" icon="el-icon-edit" ></el-button>
        </template>
      </el-table-column>

    </el-table>
    <center>
      <div class="block">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pageData.page"
          :page-sizes="[3, 5, 8]"
          :page-size="pageData.size"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </center>

    <!--    修改弹窗-->
    <el-dialog title="修改评论" :visible.sync="dialogFormVisibleUpdate">
      <el-form :model="updateComment">
        <el-form-item label="ID" :label-width="formLabelWidth">
          <el-input v-model="updateComment.commentId" autocomplete="off" disabled></el-input>
        </el-form-item>
        <el-form-item label="评论用户名" :label-width="formLabelWidth">
          <el-input v-model="updateComment.commentUsername" autocomplete="off" ></el-input>
        </el-form-item>
        <el-form-item label="评论内容" :label-width="formLabelWidth">
          <el-input v-model="updateComment.commentMsg" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="评分" :label-width="formLabelWidth">
          <el-input v-model="updateComment.ratingScore" autocomplete="off" type="number"></el-input>
        </el-form-item>
      </el-form>
      <center>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisibleUpdate = false">取 消</el-button>
          <el-button type="primary" @click="updateTheComment">确 定</el-button>
        </div>
      </center>
    </el-dialog>

    <!--    新增商品-->
    <!--    新增弹窗-->
    <el-dialog title="新增评论" :visible.sync="dialogFormVisibleAdd">
      <el-form :model="addComment">
        <el-form-item label="评论内容" :label-width="formLabelWidth">
          <el-input v-model="addComment.commentMsg" autocomplete="off" ></el-input>
        </el-form-item>
        <el-form-item label="评论用户名" :label-width="formLabelWidth">
          <el-input v-model="addComment.commentUsername" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="评分" :label-width="formLabelWidth">
          <el-input v-model="addComment.ratingScore" autocomplete="off" type="number"></el-input>
        </el-form-item>
      </el-form>
      <center>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisibleAdd = false">取 消</el-button>
          <el-button type="primary" @click="addTheComment">确 定</el-button>
        </div>
      </center>

    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      tableData: [],
      pageData: {
        page: 1,
        size: 5,
        param: null
      },
      total: 0,
      updateComment: {
        commentId: 0,
        commentUsername: null,
        commentMsg: null,
        ratingScore: 0,
      },
      dialogFormVisibleUpdate: false,
      dialogFormVisibleAdd: false,
      addComment: {
        commentUsername: null,
        commentMsg: null,
        ratingScore: 0
      },
      formLabelWidth: '120px'
    }
  },
  methods: {
    loadTableData() {
      let _this = this
      _this.$axios({
        url: 'comment/findComments',
        method: 'get',
        params: _this.pageData
      }).then(res => {
        _this.tableData = res.data.data.records
        _this.total = res.data.data.total
      }).catch(error => {
        console.log(error)
        _this.$message.error('获取数据失败')
      })
    },
    disabledComment(commentId) {
      let _this = this;
      _this.$confirm("此操作将禁用该评论，是否继续?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'comment/disabledComment/' + commentId,
          method: 'delete'
        }).then(res => {
          if (res.data.status === 200) {
            _this.$message.success(res.data.msg)
            setTimeout(() => {
              _this.loadTableData()
            }, 500)
          } else {
            _this.$message.error(res.data.msg)
          }
        })
      }).catch(error => {
        console.log(error)
        _this.$message.error('disabled comment error');
      }).catch(() => {
          _this.loadTableData();
        }
      );
    },
    deleteComment(commentId) {
      let _this = this;
      _this.$confirm("此操作将删除该评论，是否继续?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'comment/deleteComment/' + commentId,
          method: 'delete'
        }).then(res => {
          if (res.data.status === 200) {
            _this.$message.success(res.data.msg)
            setTimeout(() => {
              _this.loadTableData()
            }, 500)
          } else {
            _this.$message.error(res.data.msg)
          }
        })
      }).catch(error => {
        console.log(error)
        _this.$message.error('delete comment error');
      }).catch(() => {
          _this.loadTableData();
        }
      );
    },
    openUpdateWindow(commentId, commentUsername, commentMsg, ratingScore) {
      this.updateComment = {
        commentId: commentId,
        commentUsername: commentUsername,
        commentMsg: commentMsg,
        ratingScore: ratingScore
      }

      this.dialogFormVisibleUpdate = true
    },
    updateTheComment() {
      let _this = this
      let updateData = _this.updateComment
      _this.$axios({
        url: 'comment/updateComment',
        method: 'put',
        data: JSON.stringify(updateData)
      }).then(res => {
        if (res.data.status === 200) {
          _this.$message.success(res.data.msg)
          _this.dialogFormVisibleUpdate = false
          setTimeout(() => {
            _this.dialogFormVisibleUpdate = false
            _this.loadTableData()
          }, 500)
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(error => {
        console.log(error)
        _this.$message.error('update comment error')
      })
    },
    addTheComment() {
      let _this = this
      let addData = _this.addComment
      _this.$axios({
        url: 'comment/addComment',
        method: 'post',
        data: JSON.stringify(addData)
      }).then(res => {
        if (res.data.status === 200) {
          _this.$message.success(res.data.msg)
          _this.dialogFormVisibleAdd = false
          setTimeout(() => {
            _this.dialogFormVisibleAdd = false
            _this.loadTableData()
          }, 500)
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(error => {
        console.log(error)
        _this.$message.error('add comment error')
      })
    },
    handleSizeChange(val) {
      this.pageData.size = val;
      this.loadTableData();
    },
    handleCurrentChange(val) {
      this.pageData.page = val;
      this.loadTableData();
    },
    selectComment() {
      this.pageData.page = 1
      this.loadTableData()
    },
  },

  created() {
    this.loadTableData()
  }
}
</script>

<style scoped>

</style>

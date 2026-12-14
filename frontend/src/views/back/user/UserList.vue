<template>
  <div>
<!--    搜索框-->
    <center>
      <el-form :inline="true" :model="pageData" class="demo-form-inline">
        <el-form-item label="搜索用户名">
          <el-input v-model="pageData.param" placeholder="请输入查询用户名"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="selectUser" icon="el-icon-search"></el-button>
        </el-form-item>
      </el-form>
    </center>
<!--    新增用户按钮-->
    <el-button type="primary" @click="dialogFormVisibleAdd = true">新增用户</el-button>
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
        prop="userId"
        label="ID"
        width="60"
        align="center"
      >
      </el-table-column>
      <el-table-column
        label="头像"
        width="200"
        align="center"
      >
        <template slot-scope="scope">
          <img :src="imageUrl + scope.row.userImage" alt="" style="width: 100px;height: 80px">
        </template>
      </el-table-column>
      <el-table-column
        prop="username"
        label="账号"
        width="100"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="password"
        label="密码"
        width="100"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="userAge"
        label="年龄"
        align="center"
        width="60">
      </el-table-column>
      <el-table-column
        prop="userGender"
        label="性别"
        align="center"
        width="60">
      </el-table-column>
      <el-table-column
        prop="userEmail"
        label="邮箱"
        align="center"
        width="100">
      </el-table-column>
      <el-table-column
        prop="userPhone"
        label="联系方式"
        align="center"
        width="100">
      </el-table-column>

      <el-table-column
        prop="role.roleName"
        label="角色"
        align="center"
        width="100">
      </el-table-column>
      <el-table-column
        prop="userState"
        label="状态"
        align="center"
        width="100">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.userState"
            active-color="#13ce66"
            inactive-color="#ff4949"
            :active-value=0
            :inactive-value=1
            @change="disabledUser(scope.row.userId, scope.row.username)">
          </el-switch>
<!--          <el-button @click="deleteUser(scope.row.userId)" type="danger" size="small">查看</el-button>-->
<!--          <el-button  @click="openUpdateWindow" type="primary" size="small" icon="el-icon-edit">编辑</el-button>-->
        </template>
      </el-table-column>
      <el-table-column
        label="操作"
        align="center">
        <template slot-scope="scope">
          <el-button @click="deleteUser(scope.row.userId, scope.row.username)" type="danger" size="small" icon="el-icon-delete"></el-button>
          <el-button  @click="openUpdateWindow(scope.row.userId, scope.row.password, scope.row.userEmail, scope.row.userPhone, scope.row.role.roleName)" type="primary" size="small" icon="el-icon-edit"></el-button>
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
    <el-dialog title="修改用户" :visible.sync="dialogFormVisibleUpdate">
      <el-form :model="updateUser">
        <el-form-item label="ID" :label-width="formLabelWidth">
          <el-input v-model="updateUser.userId" autocomplete="off" disabled></el-input>
        </el-form-item>
        <el-form-item label="密码" :label-width="formLabelWidth">
          <el-input v-model="updateUser.password" autocomplete="off" type="password"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" :label-width="formLabelWidth">
          <el-input v-model="updateUser.userEmail" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="号码" :label-width="formLabelWidth">
          <el-input v-model="updateUser.userPhone" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="角色" :label-width="formLabelWidth">
          <el-select v-model="updateUser.role.roleName" placeholder="请选择角色">
            <el-option label="管理员" value="admin"></el-option>
            <el-option label="用户" value="user"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <center>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisibleUpdate = false">取 消</el-button>
          <el-button type="primary" @click="updateUserAndRole">确 定</el-button>
        </div>
      </center>
    </el-dialog>

      <!--    新增弹窗-->
<!--    新增用户-->
      <el-dialog title="新增用户" :visible.sync="dialogFormVisibleAdd">
        <el-form :model="addUser">
          <el-form-item label="账号" :label-width="formLabelWidth">
            <el-input v-model="addUser.username" autocomplete="off"></el-input>
          </el-form-item>
          <el-form-item label="密码" :label-width="formLabelWidth">
            <el-input v-model="addUser.password" autocomplete="off" type="password"></el-input>
          </el-form-item>
          <el-form-item label="年龄" :label-width="formLabelWidth">
            <el-input v-model="addUser.userAge" autocomplete="off" type="number"></el-input>
          </el-form-item>
          <el-form-item label="性别" :label-width="formLabelWidth">
            <el-select v-model="addUser.userGender" placeholder="请选择性别">
              <el-option label="男" value="男"></el-option>
              <el-option label="女" value="女"></el-option>
              <el-option label="其他" value="其他"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="邮箱" :label-width="formLabelWidth">
            <el-input v-model="addUser.userEmail" autocomplete="off"></el-input>
          </el-form-item>
          <el-form-item label="号码" :label-width="formLabelWidth">
            <el-input v-model="addUser.userPhone" autocomplete="off"></el-input>
          </el-form-item>
          <el-form-item label="角色" :label-width="formLabelWidth">
            <el-select v-model="addUser.role.roleName" placeholder="请选择角色">
              <el-option label="管理员" value="admin"></el-option>
              <el-option label="用户" value="user"></el-option>
            </el-select>
          </el-form-item>
        </el-form>
        <center>
          <div slot="footer" class="dialog-footer">
            <el-button @click="dialogFormVisibleAdd = false">取 消</el-button>
            <el-button type="primary" @click="addUserAndRole">确 定</el-button>
          </div>
        </center>

    </el-dialog>

  </div>
</template>

<script>
export default {
  data() {
    return {
      imageUrl: this.$imageUrl,
      tableData: [],
      pageData: {
        page: 1,
        size: 5,
        param: null
      },
      total: 0,
      updateUser: {
        userId: 0,
        password: null,
        userEmail: null,
        userPhone: null,
        role: {
          roleId: 2,
          roleName: null
        }
      },
      dialogFormVisibleUpdate: false,
      dialogFormVisibleAdd: false,
      formLabelWidth: '120px',
      addUser: {
        username: null,
        password: null,
        userAge: 0,
        userGender: null,
        userEmail: null,
        userPhone: null,
        role: {
          roleId: 2,
          roleName: null
        }
      }
    }
  },
  methods: {
    loadTableData() {
      let _this = this
      _this.$axios({
        url: 'user/findUsers',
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
    disabledUser(userId, username) {
      let _this = this;
      _this.$confirm("此操作将禁用" + username + "是否继续?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'user/disabledUser/' + userId,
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
        _this.$message.error('disabled user error');
      }).catch(() => {
        _this.loadTableData();
      }
    );
    },
    deleteUser(userId, username) {
      let _this = this;
      _this.$confirm("此操作将删除" + username + "是否继续?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'user/deleteUser/' + userId,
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
        _this.$message.error('delete user error');
      }).catch(() => {
          _this.loadTableData();
        }
      );
    },
    openUpdateWindow(userId, password, userEmail, userPhone, roleName) {
      this.updateUser = {
        userId: userId,
        password: password,
        userEmail: userEmail,
        userPhone: userPhone,
        role: {
          roleId: 2,
          roleName: roleName
        }
      }

      this.dialogFormVisibleUpdate = true
    },
    handleSizeChange(val) {
      this.pageData.size = val;
      this.loadTableData();
    },
    handleCurrentChange(val) {
      this.pageData.page = val;
      this.loadTableData();
    },
    selectUser() {
      this.pageData.page = 1
      this.loadTableData()
    },
    updateUserAndRole() {
      let _this = this
      let updateData = _this.updateUser
      if (updateData.role.roleName === 'admin') {
        updateData.role.roleId = 1
      } else {
        updateData.role.roleId = 2
      }
      _this.$axios({
        url: 'user/updateUserAndRole',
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
        _this.$message.error('update user and role error')
      })
    },
    addUserAndRole() {
      let _this = this
      let addData = _this.addUser
      if (addData.role.roleName === 'admin') {
        addData.role.roleId = 1
      } else {
        addData.role.roleId = 2
      }
      _this.$axios({
        url: 'user/addUserAndRole',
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
        _this.$message.error('add user and role error')
      })
    }
  },

  created() {
    this.loadTableData()
  }
}
</script>

<style scoped>

</style>

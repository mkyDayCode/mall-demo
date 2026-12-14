<template>
  <div>
    <el-descriptions class="margin-top" title="个人信息" :column="3" border>
      <template slot="extra">
      </template>
      <el-descriptions-item>
        <template slot="label">
          <i class="el-icon-user"></i>
          用户名
        </template>
        {{ username }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template slot="label">
          <i class="el-icon-key"></i>
          密码
        </template>
        {{ user.password }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template slot="label">
          <i class="el-icon-mobile-phone"></i>
          手机号
        </template>
        {{ user.userPhone }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template slot="label">
          <i class="el-icon-sunrise-1"></i>
          年龄
        </template>
        {{ user.userAge }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template slot="label">
          <i class="" id="gender"></i>
          性别
        </template>
        {{ user.userGender }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template slot="label">
          <i class="el-icon-message"></i>
          邮箱
        </template>
        {{ user.userEmail }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template slot="label">
          <i class="el-icon-star-off"></i>
          角色
        </template>
        {{ user.role.roleName }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template slot="label">
          <i class="el-icon-camera"></i>
          头像
        </template>
        <el-avatar :src="imageName" @click.native.stop="showDialog" style="cursor: pointer">
        </el-avatar>
        <el-dialog title="头像" :visible.sync="dialogVisible" width="30%" :before-close="handleClose">
          <img :src="imageName" alt="" style="max-width: 100%; height: auto">
        </el-dialog>
      </el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script>
export default {
  data() {
    return {
      username: null,
      imageName: null,
      dialogVisible: false,
      user: {
        username: null,
        password: null,
        userAge: 0,
        userGender: null,
        userEmail: null,
        userPhone: null,
        userImage: null,
        role: {
          roleId: 2,
          roleName: null
        }
      }
    }
  },
  methods: {
    loadSelf() {
      let _this = this
      _this.$axios({
        url: 'user/userInfo/' + _this.username,
        method: 'get'
      }).then(res => {
        if (res.data.status === 200) {
          _this.user = res.data.data
          _this.imageName = _this.$imageUrl + res.data.data.userImage
          if (res.data.data.userGender === '男') {
            document.getElementById('gender').className = 'el-icon-male'
          } else {
            document.getElementById('gender').className = 'el-icon-female'
          }
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(error => {
        console.log(error)
        _this.$message.error('load self error')
      })
    },
    showDialog() {
      this.dialogVisible = true
    },
    handleClose() {
      this.dialogVisible = false
    }
  },
  created() {
    this.username = sessionStorage.getItem('loginBackUsername')
    this.loadSelf()
  }
}
</script>

<style scoped>

</style>

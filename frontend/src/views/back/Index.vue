<template>
  <el-container>
    <el-header class="login-one">
      <el-row>
        <el-col :span="8">
          <div style="margin-top: 5px">
            <img :src="imageName" width="50" height="50" style="border-radius: 50%" />
          </div>
        </el-col>
        <el-col :span="8">
          <div style="margin-top: 8px">
            <el-button type="primary" round @click="goEditPassword">
              <i class="el-icon-edit"></i>修改密码</el-button>
            <el-button type="danger" round @click="logout">
              <i class="el-icon-switch-button"></i>退出登录</el-button>
            <el-button type="info" round>
              <i class="el-icon-s-tools" @click="systemManage"></i>系统管理</el-button>
          </div>
        </el-col>
        <el-col :span="8">
          <div style="margin-top: 20px;margin-left: 350px;">
            欢迎<span style="color:crimson;font-size: 20px;font-weight: 500;">{{ username }}</span>登录
          </div>
        </el-col>
      </el-row>
    </el-header>
    <el-container>
      <el-aside width="200px">
        <el-menu :default-openeds="['1']" router>
          <template v-for="x in permissionList">
            <el-submenu :index="x.permissionIndex">
              <template slot="title"><i :class="x.permissionIcon"></i>{{ x.label }}
              </template>
              <template v-for="y in x.childrenList">
                <el-menu-item :index="y.permissionUrl" style="padding-left: 60px;" :class="y.permissionIcon">{{ y.label }}</el-menu-item>
              </template>
            </el-submenu>
          </template>
        </el-menu>
      </el-aside>
      <el-container>
        <el-main>
          <router-view />
        </el-main>
        <el-footer>
          Footer
        </el-footer>
      </el-container>
    </el-container>
  </el-container>
</template>
<script>
export default {
  data() {
    return {
      username: "",
      imageName: this.$imageUrl,
      permissionList: [
        {
          "permissionIndex": "1",
          "permissionIcon": "el-icon-s-custom",
          "label": "用户管理",
          "permissionUrl": "",
          "parentId": null,
          "nodeId": null,
          "childrenList": [
            {
              "permissionIndex": "2",
              "permissionIcon": "el-icon-user",
              "label": "用户列表",
              "permissionUrl": "/back/index/userList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
            {
              "permissionIndex": "3",
              "permissionIcon": "el-icon-s-custom",
              "label": "黑名单",
              "permissionUrl": "/back/index/blackList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },]
        },
        {
          "permissionIndex": "2",
          "permissionIcon": "el-icon-user",
          "label": "个人管理",
          "permissionUrl": "",
          "parentId": null,
          "nodeId": null,
          "childrenList": [
            {
              "permissionIndex": "3",
              "permissionIcon": "el-icon-user",
              "label": "个人信息",
              "permissionUrl": "/back/index/userSelf",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
          ]
        },
        {
          "permissionIndex": "3",
          "permissionIcon": "el-icon-goods",
          "label": "商品管理",
          "permissionUrl": "",
          "parentId": null,
          "nodeId": null,
          "childrenList": [
            {
              "permissionIndex": "4",
              "permissionIcon": "el-icon-goods",
              "label": "商品信息",
              "permissionUrl": "/back/index/productList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
            {
              "permissionIndex": "5",
              "permissionIcon": "el-icon-s-goods",
              "label": "商品黑名单",
              "permissionUrl": "/back/index/blackProductList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
          ]
        },
        {
          "permissionIndex": "4",
          "permissionIcon": "el-icon-shopping-bag-1",
          "label": "热单管理",
          "permissionUrl": "",
          "parentId": null,
          "nodeId": null,
          "childrenList": [
            {
              "permissionIndex": "5",
              "permissionIcon": "el-icon-shopping-bag-1",
              "label": "热单信息",
              "permissionUrl": "/back/index/hotList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
          ]
        },
        {
          "permissionIndex": "5",
          "permissionIcon": "el-icon-phone-outline",
          "label": "订单管理",
          "permissionUrl": "",
          "parentId": null,
          "nodeId": null,
          "childrenList": [
            {
              "permissionIndex": "6",
              "permissionIcon": "el-icon-phone-outline",
              "label": "订单信息",
              "permissionUrl": "/back/index/OrderList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
          ]
        },
        {
          "permissionIndex": "6",
          "permissionIcon": "el-icon-bank-card",
          "label": "支付管理",
          "permissionUrl": "",
          "parentId": null,
          "nodeId": null,
          "childrenList": [
            {
              "permissionIndex": "7",
              "permissionIcon": "el-icon-bank-card",
              "label": "支付信息",
              "permissionUrl": "/back/index/PayList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
            {
              "permissionIndex": "8",
              "permissionIcon": "el-icon-bank-card",
              "label": "支付黑名单",
              "permissionUrl": "/back/index/InvalidList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
          ]
        },
        {
          "permissionIndex": "7",
          "permissionIcon": "el-icon-collection-tag",
          "label": "商品类别管理",
          "permissionUrl": "",
          "parentId": null,
          "nodeId": null,
          "childrenList": [
            {
              "permissionIndex": "8",
              "permissionIcon": "el-icon-collection-tag",
              "label": "商品类别信息",
              "permissionUrl": "/back/index/itemTypeList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
          ]
        },
        {
          "permissionIndex": "8",
          "permissionIcon": "el-icon-s-comment",
          "label": "评论管理",
          "permissionUrl": "",
          "parentId": null,
          "nodeId": null,
          "childrenList": [
            {
              "permissionIndex": "9",
              "permissionIcon": "el-icon-s-comment",
              "label": "评论信息",
              "permissionUrl": "/back/index/commentList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
            {
              "permissionIndex": "10",
              "permissionIcon": "el-icon-s-comment",
              "label": "评论黑名单",
              "permissionUrl": "/back/index/blackCommentList",
              "parentId": 1,
              "nodeId": 2,
              "childrenList": null
            },
          ]
        },
      ],
    };
  },
  methods:{
    logout() {
      let _this = this
      _this.$axios({
        url: 'user/logout',
        method: 'get',
      }).then(res => {
        if (res.data.status === 200) {
          _this.$message.success(res.data.msg)
          sessionStorage.clear()
          setTimeout(() => {
            _this.$router.push('/back/login')
          }, 500)
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(error => {
        console.log(error)
        _this.$message.error('logout error')
      })
      // this.$message.error("功能正在实现中");
    },
    goEditPassword(){
      this.$message.error("功能正在实现中");
    },
    systemManage(){
      this.$message.error("功能正在实现中");
    }
  },
  mounted() {
    this.imageName = this.imageName + sessionStorage.getItem('loginBackUserImage')
    this.username = this.username + sessionStorage.getItem('loginBackUsername')
  }
};
</script>

<style>
html,
body,
#app,
.el-container {
  height: 99.9%;
  margin-top: 0px;
}

.el-footer {
  background-color: #b3c0d1;
  color: #333;
  text-align: center;
  line-height: 60px;
}

.login-one {
  background-color: #1c77ac;
  background-repeat: no-repeat;
  overflow: hidden;
  height: 100%;
}

.el-main,
.el-footer {
  border: 1px blue solid;
}
</style>

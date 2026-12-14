<template>
  <div>
    <!--    搜索框-->
    <center>
      <el-form :inline="true" :model="pageData" class="demo-form-inline">
        <el-form-item label="搜索热单">
          <el-input v-model="pageData.param" placeholder="请输入查询热单名"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="selectHot" icon="el-icon-search"></el-button>
        </el-form-item>
      </el-form>
    </center>
    <!--    新增商品按钮-->
    <el-button type="primary" @click="dialogFormVisibleAdd = true">新增热单</el-button>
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
        prop="hotId"
        label="ID"
        width="60"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="hotImageName"
        label="图片"
        width="200"
        height="150"
        align="center"
      >
        <template slot-scope="scope">
          <img :src="imageUrl + scope.row.hotImageName" alt="" style="width: 150px;height: 100px">
        </template>
      </el-table-column>
      <el-table-column
        prop="hotName"
        label="热单名"
        width="200"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="hotDescription"
        label="描述"
        width="300"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="hotPrice"
        label="价格（元）"
        align="center"
        width="150">
      </el-table-column>
      <el-table-column
        label="操作"
        align="center">
        <template slot-scope="scope">
          <el-button @click="deleteHot(scope.row.hotId, scope.row.hotName)" type="danger" size="small" icon="el-icon-delete"></el-button>
          <el-button  @click="openUpdateWindow(scope.row.hotId, scope.row.hotImageName, scope.row.hotName, scope.row.hotDescription, scope.row.hotPrice)" type="primary" size="small" icon="el-icon-edit" ></el-button>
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
    <el-dialog title="修改商品" :visible.sync="dialogFormVisibleUpdate">
      <el-form :model="updateHot">
        <el-form-item label="ID" :label-width="formLabelWidth">
          <el-input v-model="updateHot.hotId" autocomplete="off" disabled></el-input>
        </el-form-item>
        <el-form-item label="热单名" :label-width="formLabelWidth">
          <el-input v-model="updateHot.hotName" autocomplete="off" ></el-input>
        </el-form-item>
        <el-form-item label="描述" :label-width="formLabelWidth">
          <el-input v-model="updateHot.hotDescription" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="价格" :label-width="formLabelWidth">
          <el-input v-model="updateHot.hotPrice" autocomplete="off"></el-input>
        </el-form-item>
      </el-form>
      <center>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisibleUpdate = false">取 消</el-button>
          <el-button type="primary" @click="updateTheHot">确 定</el-button>
        </div>
      </center>
    </el-dialog>

    <!--    新增商品-->
    <!--    新增弹窗-->
    <el-dialog title="新增热单" :visible.sync="dialogFormVisibleAdd">
      <el-form :model="addHot">
<!--        这里要选择设置热单的图片-->
        <el-form-item label="图片名" :label-width="formLabelWidth">
          <el-input v-model="addHot.hotImageName" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="热单名" :label-width="formLabelWidth">
          <el-input v-model="addHot.hotName" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="描述" :label-width="formLabelWidth">
          <el-input v-model="addHot.hotDescription" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="价格" :label-width="formLabelWidth">
          <el-input v-model="addHot.hotPrice" autocomplete="off" type="number"></el-input>
        </el-form-item>
      </el-form>
      <center>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisibleAdd = false">取 消</el-button>
          <el-button type="primary" @click="addTheHot">确 定</el-button>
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
      updateHot: {
        hotId: 0,
        hotName: null,
        hotDescription: null,
        hotPrice: 0,
      },
      dialogFormVisibleUpdate: false,
      dialogFormVisibleAdd: false,
      addHot: {
        hotImageName: null,
        hotName: null,
        hotDescription: null,
        hotPrice: 0,
      },
      formLabelWidth: '120px'
    }
  },
  methods: {
    loadTableData() {
      let _this = this
      _this.$axios({
        url: 'hot/findHotList',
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
    deleteHot(hotId, hotName) {
      let _this = this;
      _this.$confirm("此操作将删除" + hotName + "是否继续?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'hot/deleteHot/' + hotId,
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
        _this.$message.error('delete hot error');
      }).catch(() => {
          _this.loadTableData();
        }
      );
    },
    openUpdateWindow(hotId, hotImageName, hotName, hotDescription, hotPrice) {
      this.updateHot = {
        hotId: hotId,
        hotImageName: hotImageName,
        hotName: hotName,
        hotDescription: hotDescription,
        hotPrice: hotPrice
      }

      this.dialogFormVisibleUpdate = true
    },
    updateTheHot() {
      let _this = this
      let updateData = _this.updateHot
      _this.$axios({
        url: 'hot/updateHot',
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
        _this.$message.error('update hot error')
      })
    },
    addTheHot() {
      let _this = this
      let addData = _this.addHot
      _this.$axios({
        url: 'hot/addHot',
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
    },
    handleSizeChange(val) {
      this.pageData.size = val;
      this.loadTableData();
    },
    handleCurrentChange(val) {
      this.pageData.page = val;
      this.loadTableData();
    },
    selectHot() {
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
